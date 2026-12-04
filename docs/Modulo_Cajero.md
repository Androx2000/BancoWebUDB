# Módulo Cajero (Yesenia) – cómo funciona

El rol **Cajero** entra por el login (`cajero` / `Cajero123`) y cae en `/cajero/index.jsp`, que lo redirige al
**panel de ventanilla** (`/cajero/inicio`). Todo lo que cuelga de `/cajero/*` ya está protegido por `SeguridadFilter`
(sin sesión → login; otro rol → 403; sin caché).

A diferencia del Cliente, el cajero atiende a **todos** los clientes: puede operar sobre cualquier cuenta, pero
siempre a partir de un dato que le da el cliente (número de cuenta, DUI o nombre).

## Pantallas

| URL | Servlet | Vista (`WEB-INF/vistas/cajero/`) | Qué hace |
|---|---|---|---|
| `GET /cajero/inicio` | `InicioCajeroServlet` | `inicio.jsp` | Accesos rápidos y resumen del día: total depositado, total retirado, transferencias y últimos 10 movimientos |
| `GET /cajero/cuentas?q=` | `BuscarCuentasServlet` | `cuentas.jsp` | Busca cuentas por número, DUI o nombre (mín. 3 caracteres) con botones Depositar / Retirar / Transferir / Movimientos |
| `GET/POST /cajero/deposito` | `DepositoServlet` | `deposito.jsp` | Busca la cuenta, muestra titular, estado y saldo, y registra el depósito |
| `GET/POST /cajero/retiro` | `RetiroServlet` | `retiro.jsp` | Igual que el depósito, pero **exige el DUI del titular** y saldo suficiente |
| `GET/POST /cajero/transferencia` | `TransferenciaServlet` | `transferencia.jsp` | Transferencia entre dos cuentas activas cualesquiera |
| `GET /cajero/movimientos?cuenta=` | `HistorialServlet` | `movimientos.jsp` | Saldo e historial de una cuenta, lo más reciente primero |
| `GET /cajero/comprobante?id=` | `ComprobanteServlet` | `comprobante.jsp` | Comprobante imprimible de una operación |

Otras clases del paquete `sv.udb.banco.web.cajero`:

- `Ventanilla`: token anti-CSRF, mensajes *flash* (sobreviven a una redirección) y carga de la cuenta pedida
  (valida el formato `AA-0000-000000` antes de consultar).
- `FilaCaja`: JavaBean de presentación (fecha formateada, monto con signo, cuenta y titular) para que la JSP no tenga lógica.

Las vistas comparten `cabecera.jspf` (encabezado común + menú del cajero), `pie.jspf`, `buscarCuenta.jspf`
(formulario para cargar una cuenta) y `datosCuenta.jspf` (ficha de la cuenta). Estilos: `css/cajero.css`, que se
apoya en `estilos.css` y en los estilos generales de tablas y paneles de `cliente.css`.

Toda la lógica de dinero es la de la Fase 2 (`TransaccionServicio.depositar / retirar / transferir`); el módulo no
tiene SQL propio.

## Recorrido de una operación (MVC)

```
Navegador → SeguridadFilter → Servlet → Servicio (Fase 2) → DAO → MySQL
                                  └──→ JSP (solo muestra datos) → HTML
```

Ejemplo, retiro:

1. `GET /cajero/retiro?cuenta=AH-2026-000001` → el cajero ve titular, estado y saldo (no se muestra el DUI).
2. `POST /cajero/retiro` → token CSRF válido (si no, 403).
3. El DUI escrito tiene formato `00000000-0` y **coincide con el titular** de la cuenta; si no, se rechaza y queda en el log.
4. Monto válido (`CuentaServicio.leerMonto`: > 0, máx. 2 decimales).
5. `TransaccionServicio.retirar` → transacción con `SELECT … FOR UPDATE`, cuenta activa, saldo suficiente, commit/rollback.
6. Éxito: **redirect** al comprobante con mensaje flash (Post/Redirect/Get: F5 no repite el retiro).
   Error de negocio (`BancoException`): vuelve al formulario con HTTP 400, el mensaje y lo que se había escrito.

## Seguridad del módulo

- Solo el rol Cajero entra a `/cajero/*` (filtro del módulo base).
- Token CSRF en los tres formularios que mueven dinero (depósito, retiro, transferencia).
- Retiro solo con el DUI del titular; la pantalla no muestra el DUI para que el cajero tenga que pedir el documento.
- Post/Redirect/Get: recargar el comprobante no repite la operación.
- Solo `PreparedStatement` (DAO de la Fase 2); los números de cuenta se validan con una expresión regular antes de consultar.
- Salida escapada con `<c:out>` (descripciones, nombres, búsqueda).
- Cada operación queda en el log con el usuario del cajero (`Depósito web #15 por cajero=cajero ...`).
- Errores técnicos (`DatosException`) van a la página de error genérica; el detalle queda en el log.

## Preguntas probables en la defensa

1. **¿Por qué el cajero puede ver todas las cuentas y el cliente no?** Porque atiende a cualquier cliente en ventanilla; el filtro garantiza que solo un usuario con rol Cajero llegue a `/cajero/*`.
2. **¿Cómo se evita que alguien retire dinero solo sabiendo el número de cuenta?** El retiro exige el DUI del titular y el servidor lo compara con el de la cuenta.
3. **¿Qué pasa si se cae la conexión a mitad de una transferencia?** Rollback: o se aplican débito y crédito, o ninguno (`BaseDatos.transaccion`).
4. **¿Y si dos cajeros retiran de la misma cuenta al mismo tiempo?** `SELECT … FOR UPDATE` bloquea la fila: el segundo espera y ve el saldo ya actualizado.
5. **¿Por qué redirigir al comprobante?** Para que F5 no reenvíe el POST y duplique el depósito o el retiro (PRG).
6. **¿Qué es CSRF?** Que otra página haga que el navegador del cajero envíe un POST con su sesión. Cada formulario lleva un token secreto de la sesión.
7. **¿Dónde están las reglas de negocio?** En `TransaccionServicio` de la Fase 2; el Servlet solo lee el formulario, llama al servicio y elige la vista.

## Pruebas manuales sugeridas

| Caso | Resultado esperado |
|---|---|
| Entrar como `ana` a `/banco/cajero/inicio` | 403 |
| Depósito de `50.00` a una cuenta activa | Comprobante, saldo +50 |
| Depósito de `0`, `-5`, `10.555`, `abc` | Mensaje de error, saldo igual |
| Retiro con DUI de otra persona | "El DUI no coincide…", saldo igual |
| Retiro mayor que el saldo | "Saldo insuficiente", saldo igual |
| Operar sobre una cuenta bloqueada | No aparece el formulario; por POST directo el servicio la rechaza |
| Transferencia a la misma cuenta | "deben ser diferentes" |
| F5 en el comprobante | No se repite la operación |
| `<script>alert(1)</script>` como descripción | Se muestra como texto |
