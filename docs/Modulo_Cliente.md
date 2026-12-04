# Módulo Cliente (Alan) – cómo funciona

El rol **Cliente** entra por el login de `UsuarioServicio`/`LoginServlet` y cae en `/cliente/index.jsp`, que lo
redirige a **Mis cuentas**. Todo lo que cuelga de `/cliente/*` ya está protegido por `SeguridadFilter`
(sin sesión → login; otro rol → 403; sin caché).

## Pantallas

| URL | Servlet | Vista (`WEB-INF/vistas/cliente/`) | Qué hace |
|---|---|---|---|
| `GET /cliente/cuentas` | `CuentasServlet` | `cuentas.jsp` | Cuentas del cliente y saldo total |
| `GET /cliente/movimientos?cuenta=` | `MovimientosServlet` | `movimientos.jsp` | Historial de una cuenta propia, lo más reciente primero |
| `GET/POST /cliente/transferir` | `TransferirServlet` | `transferir.jsp` | Transferencia desde una cuenta propia activa a cualquier cuenta activa |

Otras clases del paquete `sv.udb.banco.web.cliente`:

- `AccesoCuentas`: regla central de seguridad. El `idCliente` sale de la **sesión** (nunca de un parámetro) y cada número
  de cuenta recibido se comprueba contra él. Cuenta ajena o inexistente → misma respuesta (404 al consultar, 403 al transferir).
- `FilaMovimiento`: JavaBean de presentación (fecha formateada, monto con signo) para que la JSP no tenga lógica.
- `Formulario`: token anti-CSRF y mensajes *flash* (sobreviven a una redirección).

Las vistas comparten `cabecera.jspf` (usa el `encabezado.jspf` común + menú) y `pie.jspf`; sus estilos están en `css/cliente.css`.

## Recorrido de una petición (MVC)

```
Navegador → SeguridadFilter → Servlet → Servicio (Fase 2) → DAO → MySQL
                                  └──→ JSP (solo muestra datos) → HTML
```

Ejemplo, transferir: `POST /cliente/transferir` →
1. token CSRF válido (si no, 403) →
2. la cuenta origen es del cliente (si no, 403) →
3. formato del destino `AA-0000-000000` y monto válido (`CuentaServicio.leerMonto`: > 0, máx. 2 decimales) →
4. `TransaccionServicio.transferir` (atómico: commit/rollback, `SELECT … FOR UPDATE`, reglas de negocio) →
5. éxito: **redirect** a movimientos con mensaje flash (Post/Redirect/Get: F5 no repite la transferencia);
   error de negocio (`BancoException`): vuelve al formulario con HTTP 400 y el mensaje.

## Seguridad del módulo

- Un cliente solo ve y usa **sus** cuentas.
- Token CSRF en el formulario de transferencia.
- Solo `PreparedStatement` (DAO de la Fase 2); probado con `x' OR 1=1 --` → 404.
- Salida escapada con `<c:out>` (probado con `<script>` en la descripción).
- Mensajes de error de negocio claros; errores técnicos van a la página de error genérica.

## Preguntas probables en la defensa

1. **¿Qué impide ver cuentas de otro cliente?** `idCliente` viene de la sesión y `AccesoCuentas` verifica cada cuenta pedida.
2. **¿Qué es CSRF?** Que otro sitio haga que el navegador envíe un POST con tu sesión. Cada formulario lleva un token secreto de la sesión.
3. **¿Por qué redirigir tras transferir?** Para que F5 no reenvíe el POST y duplique el dinero (PRG).
4. **¿Y si falla a mitad de la transferencia?** Rollback: o se aplican débito y crédito, o ninguno.
5. **¿Forward vs redirect?** Forward: el servidor pasa la petición a la JSP (misma petición). Redirect: el navegador hace una petición nueva.
6. **¿Por qué las JSP están en WEB-INF?** Para que solo se llegue a ellas desde un Servlet.
7. **¿Quién valida el rol?** `SeguridadFilter` (módulo base): por carpeta `/cliente/*`.

## Pruebas

51 pruebas HTTP automatizadas (acceso por rol, cuentas ajenas, CSRF, validaciones de monto, cuenta destino bloqueada,
XSS, F5, logout): todas OK. Se ejecutaron sobre Tomcat 9 + MariaDB con una copia `javax` del mismo código; falta
confirmarlo en Tomcat 10.1 + MySQL 8.
