# Módulo Administrador (Blanca)

Rutas (todas protegidas por `SeguridadFilter`: solo rol Administrador; cualquier otro rol recibe 403):

| Ruta | Qué hace | Servlet | Vista |
|---|---|---|---|
| `/admin/index.jsp` | Inicio con accesos a los módulos | — | `admin/index.jsp` |
| `/admin/clientes` | Listar, buscar, registrar y editar clientes (no se borran: Activo/Inactivo/Bloqueado) | `web/admin/ClientesServlet` | `vistas/admin/clientes.jsp` |
| `/admin/cuentas` | Consultar, abrir cuenta y cambiar estado (Activa/Bloqueada/Cerrada) | `web/admin/CuentasServlet` | `vistas/admin/cuentas.jsp` |
| `/admin/reportes` | Los 8 reportes de la Fase 2, en pantalla y exportables a CSV | `web/admin/ReportesServlet` | `vistas/admin/reportes.jsp` |
| `/admin/usuarios` | Crear usuarios con rol y activar/desactivar | `web/admin/UsuariosServlet` | `vistas/admin/usuarios.jsp` |

Usuario de prueba: `admin` / `Admin123`.

## Archivos nuevos (no se modificó ningún archivo de otro compañero, salvo `admin/index.jsp`, que era la base para este módulo)

```
src/main/java/sv/udb/banco/web/admin/   AdminServlet (base), Formulario (CSRF + mensajes),
                                        ClientesServlet, CuentasServlet, ReportesServlet, UsuariosServlet
src/main/java/sv/udb/banco/datos/UsuarioAdminDAO.java        listar / crear / activar usuarios (JDBC)
src/main/java/sv/udb/banco/servicio/UsuarioAdminServicio.java reglas de usuarios (validación, hash, un usuario por cliente)
src/main/webapp/WEB-INF/vistas/admin/   cabecera.jspf, pie.jspf, clientes.jsp, cuentas.jsp, reportes.jsp, usuarios.jsp
src/main/webapp/css/admin.css
```
`UsuarioAdminDAO`/`UsuarioAdminServicio` están aparte de `UsuarioDAO`/`UsuarioServicio` (login) para no tocar ese código.

## Cómo está hecho (MVC)
- **Servlet** (controlador): lee parámetros, valida el token CSRF, llama a los servicios de la Fase 2 y deja los datos en `request`; luego hace `forward` al JSP.
- **JSP** (vista): solo muestra con JSTL (`c:forEach`, `c:if`, `fmt:formatNumber`) y `<c:out>`; no tiene SQL ni reglas de negocio.
- **Servicio/DAO**: las reglas y el SQL (con `PreparedStatement`) son los de la Fase 2.
- **Errores**: `BancoException` → mensaje para el usuario; `DatosException` u otra → mensaje genérico y detalle en el log.
- **Post/Redirect/Get**: después de guardar se redirige y el mensaje de éxito viaja en la sesión (refrescar no repite la operación).

## Seguridad del módulo
1. Filtro por rol (`/admin/*` → 403 si no es Administrador) y páginas sin caché.
2. **CSRF**: todo POST lleva el campo `csrf`; si no coincide con el de la sesión → 403.
3. **XSS**: todo dato del usuario se imprime con `<c:out>`; las filas de reportes se formatean en el servlet y también salen con `<c:out>`.
4. **CSV**: neutraliza celdas que empiezan con `=`, `+`, `-` o `@` (inyección de fórmulas en Excel) y lleva BOM para las tildes.
5. Claves nuevas: hash PBKDF2 (`Claves.hashear`), mínimo 8 caracteres con letras y números; las claves nunca se devuelven al formulario.
6. El administrador no puede desactivarse a sí mismo; un usuario Cliente exige un cliente Activo y sin usuario previo.

## Casos de prueba (85, todos OK)
Se ejecutaron con peticiones HTTP reales contra Tomcat 10.1 y la base de datos con los scripts `01` y `02`:
acceso sin sesión (redirige a login) y 403 para Cajero y Cliente en las 5 rutas; CSRF sin token → 403 (3 servlets);
clientes (listar, buscar por nombre y DUI, registrar, DUI duplicado, DUI inválido conserva lo escrito, XSS escapado, editar, estado, cliente inexistente);
cuentas (listar, buscar, monto bajo el mínimo, monto no numérico, abrir, bloquear, cerrar con saldo > 0 rechazado, reactivar, cuenta inexistente, estado inválido);
reportes (los 8 tipos, por cuenta sin cuenta, fecha inválida, reporte inválido, CSV con BOM/adjunto/tildes);
usuarios (crear, duplicado, clave débil, confirmación distinta, nombre inválido, rol Cliente con DUI, cliente ya asignado, cliente bloqueado, DUI inexistente, desactivar/reactivar y verificar que el desactivado no entra, no autodesactivarse);
cierre de sesión.

## Preguntas de defensa
- **¿Por qué el servlet no escribe HTML?** Para separar controlador y vista (MVC); el JSP solo presenta.
- **¿Qué evita el token CSRF?** Que otra página haga que el navegador del admin envíe un POST (por ejemplo crear un usuario) sin que él lo sepa.
- **¿Por qué los clientes no se borran?** Tienen cuentas y movimientos; se inactivan para conservar el historial.
- **¿Por qué `<c:out>`?** Escapa HTML: un nombre como `<script>` se muestra como texto y no se ejecuta.
- **¿Dónde está la regla de “cerrar solo con saldo $0”?** En `CuentaServicio.cambiarEstado` (capa de servicio, la misma de la versión Desktop); el servlet solo muestra el mensaje.
- **¿Por qué se guarda el hash y no la clave?** Si se filtra la base, las claves no se pueden leer; PBKDF2 con sal es lento a propósito.
