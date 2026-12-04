# Banco Académico UDB · Fase 3 (Web)

Migración del sistema bancario de escritorio (Fases 1 y 2) a una aplicación web con
**HTML, JSP, Servlets, JavaBeans, JDBC, MySQL y Apache Tomcat**.

La lógica de negocio de la Fase 2 (paquetes `modelo`, `datos` y `servicio`) se reutiliza tal cual;
solo cambia la capa de presentación: las pantallas Swing se reemplazan por Servlets y JSP.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o superior |
| Maven | 3.9 (viene incluido en IntelliJ) |
| MySQL | 8.x |
| Apache Tomcat | **10.1** (usa `jakarta.servlet`; Tomcat 9 no sirve) |

## Instalación

### 1. Base de datos

Ejecutar en MySQL Workbench, **en este orden**:

1. `sql/01_banco_academico_udb.sql`: base `banco_academico_udb` con clientes, cuentas y transacciones (el de la Fase 2). **Ojo: borra y vuelve a crear la base.**
2. `sql/02_usuarios.sql`: tabla `usuario` con los roles y los usuarios de prueba.

### 2. Conexión

Copiar `src/main/resources/db.properties.ejemplo` como `src/main/resources/db.properties`
y poner la clave de MySQL de cada uno. Ese archivo está en `.gitignore`: **no se sube**.

### 3. Compilar y ejecutar

```
mvn clean package
```

Genera `target/banco.war`. Para ejecutarlo:

1. Copiar `target/banco.war` a la carpeta `webapps` de Tomcat.
2. Iniciar Tomcat con `bin/startup.bat` y apagarlo con `bin/shutdown.bat`.
3. Abrir <http://localhost:8080/banco/>

En IntelliJ también se puede crear una configuración **Tomcat Server → Local** que despliegue
el artefacto `BancoWebUDB:war exploded` con el contexto `/banco`.

Si al iniciar aparece `FATAL ... No hay conexión con MySQL` en `logs/banco.log` de Tomcat,
revisar `db.properties` y que el servicio de MySQL esté encendido.

## Usuarios de prueba

| Usuario | Clave | Rol | Página de inicio |
|---|---|---|---|
| `admin` | `Admin123` | Administrador | `/admin/index.jsp` |
| `cajero` | `Cajero123` | Cajero | `/cajero/index.jsp` |
| `ana` | `Cliente123` | Cliente (CLI-0001) | `/cliente/index.jsp` |
| `maria` | `Cliente123` | Cliente (CLI-0003, **bloqueado**: no puede entrar) | — |

Las claves se guardan como hash PBKDF2, nunca en texto plano. Para generar el hash de una clave nueva:

```
java -cp target/classes sv.udb.banco.seguridad.Claves MiClave123
```

## Estructura

```
src/main/java/sv/udb/banco/
├── modelo/      JavaBeans: Cliente, Cuenta, Movimiento, Usuario, Rol...      (Fase 2 + Usuario/Rol)
├── datos/       Conexion, BaseDatos (transacciones) y los DAO con JDBC         (Fase 2 + UsuarioDAO)
├── servicio/    Reglas de negocio: ClienteServicio, CuentaServicio,
│                TransaccionServicio, ReporteServicio, UsuarioServicio          (Fase 2 + UsuarioServicio)
├── seguridad/   Claves: hash de contraseñas
└── web/         Servlets, filtro y listener
    ├── LoginServlet      GET/POST /login
    ├── LogoutServlet     POST /logout
    ├── SeguridadFilter   protege /admin/*, /cajero/*, /cliente/* y /estado
    ├── Sesion            usuario de la sesión y página de inicio de cada rol
    ├── AppListener       prueba MySQL al iniciar y libera el driver al detenerse
    └── EstadoServlet     /estado: diagnóstico (solo administrador)

src/main/webapp/
├── admin/  cajero/  cliente/      páginas de cada rol (protegidas por el filtro)
├── css/estilos.css                estilos comunes
└── WEB-INF/
    ├── web.xml                    UTF-8, sesión de 20 min, cookie HttpOnly, páginas de error
    └── vistas/                    JSP que el navegador no puede abrir directo
        ├── login.jsp
        ├── encabezado.jspf        barra con usuario, rol y "Cerrar sesión"
        └── error.jsp              errores 403, 404 y 500
```

## Seguridad

- **Login:** `UsuarioServicio.autenticar()` verifica el hash y responde el mismo mensaje si el usuario no existe o la clave está mal. Los clientes bloqueados o inactivos no pueden entrar.
- **Sesión:** al iniciar sesión se crea una sesión nueva (evita la fijación de sesión). El usuario se guarda **sin** el hash de la clave. La sesión expira a los 20 minutos de inactividad.
- **Roles:** `SeguridadFilter` corre antes de cada página protegida. Sin sesión → login; rol equivocado → **403**. Las páginas protegidas no se guardan en caché.
- **Cerrar sesión:** es un `POST` que invalida la sesión y borra la cookie.

## Cómo agregar un módulo (para el grupo)

| Rol | Responsable | Carpeta | Ejemplo de servlet |
|---|---|---|---|
| Administrador | Blanca | `admin/` | `@WebServlet("/admin/clientes")` |
| Cajero | Yesenia | `cajero/` | `@WebServlet("/cajero/deposito")` |
| Cliente | Alan | `cliente/` | `@WebServlet("/cliente/movimientos")` |

Reglas:

1. **La URL del servlet va dentro de la carpeta del rol.** Si no, el filtro no la protege.
2. **Los JSP del módulo van en `WEB-INF/vistas/<rol>/`** y se muestran con `forward` desde el servlet (patrón MVC: el servlet llama al servicio y el JSP solo muestra).
3. **No escribir SQL en servlets ni en JSP.** Usar los servicios de la Fase 2 (`TransaccionServicio`, `CuentaServicio`...). Si falta una consulta, se agrega en el DAO y el servicio correspondientes.
4. **Errores:** `BancoException` trae un mensaje listo para mostrar al usuario; `DatosException` es un error técnico (mostrar un mensaje genérico; el detalle ya queda en el log).
5. **Usuario actual:** `Sesion.usuario(request)` en Java, o `${sessionScope.usuario}` en JSP. Para el rol Cliente, `usuario.getIdCliente()` es su cliente: **mostrar solo sus cuentas**.
6. **Mostrar datos con `<c:out>`** (evita XSS) y usar `POST` en todo formulario que cambie datos.
7. **Encabezado común:** `<%@ include file="/WEB-INF/vistas/encabezado.jspf" %>` al inicio del `<body>` (requiere el taglib `c`).
8. **Git:** trabajar en una rama propia (`blanca/admin`, `yesenia/cajero`, `alan/cliente`) y abrir un Pull Request a `main`. No subir `db.properties`, `target/` ni `.idea/`.

## Módulo Cliente (Alan)

Mis cuentas, mis movimientos y transferencias entre cuentas, solo con las cuentas del propio cliente.
Detalle y preguntas de defensa en [`docs/Modulo_Cliente.md`](docs/Modulo_Cliente.md).
Rutas: `/cliente/cuentas`, `/cliente/movimientos`, `/cliente/transferir` (usuario de prueba: `ana` / `Cliente123`).

## Módulo Cajero (Yesenia)

Operaciones de ventanilla sobre cualquier cuenta: búsqueda por número, DUI o nombre, depósitos, retiros (con DUI del
titular), transferencias, saldo e historial, comprobante imprimible y resumen de los movimientos del día.
Detalle y preguntas de defensa en [`docs/Modulo_Cajero.md`](docs/Modulo_Cajero.md).
Rutas: `/cajero/inicio`, `/cajero/cuentas`, `/cajero/deposito`, `/cajero/retiro`, `/cajero/transferencia`,
`/cajero/movimientos`, `/cajero/comprobante` (usuario de prueba: `cajero` / `Cajero123`).

## Tecnologías

Java 17 · Jakarta Servlet 6.0 / JSP 3.1 · JSTL 3.0 · Apache Tomcat 10.1 · MySQL 8 + Connector/J 8.4 · Log4J 2.24 · Maven
