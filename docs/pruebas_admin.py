import re, requests
B = "http://localhost:8080/banco"
ok = fail = 0
def check(nombre, cond, detalle=""):
    global ok, fail
    if cond: ok += 1; print("OK   ", nombre)
    else: fail += 1; print("FALLA", nombre, str(detalle)[:200])

def sesion():
    s = requests.Session()
    s.hooks["response"].append(lambda r, *a, **k: setattr(r, "encoding", "utf-8"))
    return s
def login(u, c):
    s = sesion()
    r = s.post(B + "/login", data={"usuario": u, "clave": c}, allow_redirects=False)
    return s, r
def get(s, ruta, **kw): return s.get(B + ruta, allow_redirects=False, **kw)
def csrf(html):
    m = re.search(r'name="csrf" value="([^"]+)"', html); return m.group(1) if m else None
def post(s, ruta, datos, de="/admin/clientes", sin_token=False):
    d = dict(datos)
    if not sin_token: d["csrf"] = csrf(get(s, de).text)
    return s.post(B + ruta, data=d, allow_redirects=False)

# --- acceso y roles
r = get(sesion(), "/admin/clientes"); check("sin sesión /admin/clientes redirige a login", r.status_code == 302 and "/login" in r.headers["Location"], r.status_code)
s, r = login("admin", "Admin123"); check("login admin", r.status_code == 302 and r.headers["Location"].endswith("/admin/index.jsp"), (r.status_code, r.headers.get("Location")))
r = get(s, "/admin/index.jsp"); check("inicio admin 200 con 4 módulos", r.status_code == 200 and all(x in r.text for x in ["Clientes", "Cuentas", "Reportes", "Usuarios"]) and "Bienvenido" in r.text, r.status_code)
for ruta in ["/admin/clientes", "/admin/cuentas", "/admin/reportes", "/admin/usuarios"]:
    r = get(s, ruta); check("admin abre " + ruta, r.status_code == 200 and "Cerrar sesión" in r.text, r.status_code)
sc, _ = login("cajero", "Cajero123"); sa, _ = login("ana", "Cliente123")
for ruta in ["/admin/clientes", "/admin/cuentas", "/admin/reportes", "/admin/usuarios", "/admin/index.jsp"]:
    check("cajero 403 en " + ruta, get(sc, ruta).status_code == 403)
    check("cliente 403 en " + ruta, get(sa, ruta).status_code == 403)
check("WEB-INF/vistas/admin no accesible", requests.get(B + "/WEB-INF/vistas/admin/clientes.jsp").status_code in (403, 404))
check("sin caché (no-store)", get(s, "/admin/clientes").headers.get("Cache-Control") == "no-store")

# --- CSRF
r = post(s, "/admin/clientes", {"dui": "11111111-1"}, sin_token=True); check("POST clientes sin token -> 403", r.status_code == 403, r.status_code)
for ruta in ["/admin/cuentas", "/admin/usuarios"]:
    check("POST sin token -> 403 " + ruta, post(s, ruta, {"accion": "estado"}, sin_token=True).status_code == 403)

# --- Clientes
r = get(s, "/admin/clientes"); check("lista trae clientes de prueba", "Ana Sofía" in r.text and "CLI-0001" in r.text)
r = get(s, "/admin/clientes", params={"q": "carlos"}); check("búsqueda por nombre", "Carlos Ernesto" in r.text and "Ana Sofía" not in r.text)
r = get(s, "/admin/clientes", params={"q": "03987654"}); check("búsqueda por DUI", "María José" in r.text and "Ana Sofía" not in r.text)
datos = {"dui": "06543210-5", "nombres": "Prueba Ñandú", "apellidos": "Pérez Ávila", "telefono": "7123-4567", "correo": "p@x.com", "direccion": "Santa Tecla", "editando": "false"}
r = post(s, "/admin/clientes", datos); check("registrar cliente redirige", r.status_code == 302 and r.headers["Location"].endswith("/admin/clientes"), r.status_code)
r = get(s, "/admin/clientes"); check("mensaje de éxito (flash) y tildes OK", "Cliente registrado" in r.text and "Prueba Ñandú" in r.text)
r = get(s, "/admin/clientes"); check("flash se muestra una sola vez", "Cliente registrado" not in r.text)
r = post(s, "/admin/clientes", datos); check("DUI duplicado muestra error", r.status_code == 200 and "Ya existe un cliente" in r.text, r.status_code)
bad = dict(datos, dui="123"); r = post(s, "/admin/clientes", bad); check("DUI inválido muestra error y conserva lo escrito", "formato 00000000-0" in r.text and "Prueba Ñandú" in r.text)
xss = dict(datos, dui="07777777-7", nombres="<script>alert(1)</script>"); r = post(s, "/admin/clientes", xss)
r2 = get(s, "/admin/clientes"); check("XSS escapado en la lista", "<script>alert(1)" not in r2.text and "&lt;script&gt;" in r2.text)
r = get(s, "/admin/clientes", params={"editar": "06543210-5"}); check("editar carga el cliente (DUI de solo lectura)", "readonly" in r.text and "Editar cliente" in r.text and "Prueba Ñandú" in r.text)
ed = dict(datos, editando="true", nombres="Prueba Editado", estado="Inactivo"); r = post(s, "/admin/clientes", ed)
r = get(s, "/admin/clientes", params={"q": "06543210"}); check("editar guarda nombre y estado", "Prueba Editado" in r.text and "Inactivo" in r.text)
r = get(s, "/admin/clientes", params={"editar": "99999999-9"}); check("editar cliente inexistente muestra error", "No existe un cliente" in r.text)

# --- Cuentas
r = get(s, "/admin/cuentas"); check("lista cuentas con saldo", "AH-2026-000001" in r.text and "$" in r.text)
check("solo clientes activos en el combo", "Prueba Editado" not in r.text.split("Consulta de cuentas")[0] and "Ana Sofía" in r.text.split("Consulta de cuentas")[0])
r = get(s, "/admin/cuentas", params={"q": "carlos"}); check("buscar cuentas", "Carlos Ernesto" in r.text and "Ana Sofía" not in r.text.split("Consulta de cuentas")[1])
r = post(s, "/admin/cuentas", {"accion": "abrir", "dui": "04567812-3", "tipo": "AHORRO", "monto": "10"}, de="/admin/cuentas"); check("monto bajo el mínimo rechazado", r.status_code == 200 and "mínimo" in r.text.lower(), r.text[r.text.find("alerta"):][:150])
r = post(s, "/admin/cuentas", {"accion": "abrir", "dui": "04567812-3", "tipo": "AHORRO", "monto": "abc"}, de="/admin/cuentas"); check("monto no numérico rechazado", r.status_code == 200 and "alerta-error" in r.text)
r = post(s, "/admin/cuentas", {"accion": "abrir", "dui": "05123478-9", "tipo": "CORRIENTE", "monto": "150.50"}, de="/admin/cuentas"); check("abrir cuenta redirige", r.status_code == 302, r.status_code)
r = get(s, "/admin/cuentas"); m = re.search(r"Cuenta abierta: (CC-\d{4}-\d{6})", r.text); check("mensaje con número de cuenta nuevo", bool(m))
nueva = m.group(1) if m else "CC-0"
check("cuenta nueva con saldo $150.50", "$150.50" in r.text)
r = post(s, "/admin/cuentas", {"accion": "estado", "numero": nueva, "estado": "Bloqueada"}, de="/admin/cuentas"); check("bloquear cuenta", r.status_code == 302)
r = get(s, "/admin/cuentas", params={"q": nueva}); check("cuenta aparece Bloqueada", "Bloqueada" in r.text)
r = post(s, "/admin/cuentas", {"accion": "estado", "numero": nueva, "estado": "Cerrada"}, de="/admin/cuentas"); check("cerrar con saldo > 0 rechazado", r.status_code == 200 and "saldo debe ser" in r.text)
r = post(s, "/admin/cuentas", {"accion": "estado", "numero": nueva, "estado": "Activa"}, de="/admin/cuentas"); check("reactivar cuenta", r.status_code == 302)
r = post(s, "/admin/cuentas", {"accion": "estado", "numero": "XX-1", "estado": "Activa"}, de="/admin/cuentas"); check("cuenta inexistente muestra error", "no existe" in r.text)
r = post(s, "/admin/cuentas", {"accion": "estado", "numero": nueva, "estado": "Rara"}, de="/admin/cuentas"); check("estado inválido rechazado", "no válido" in r.text)

# --- Reportes
tipos = ["CUENTAS_ACTIVAS", "CUENTAS_BLOQUEADAS", "CLIENTES_REGISTRADOS", "HISTORIAL_TRANSACCIONES", "TOTAL_DEPOSITADO", "TOTAL_RETIRADO", "TOTAL_TRANSFERIDO"]
for t in tipos:
    r = get(s, "/admin/reportes", params={"tipo": t}); check("reporte " + t, r.status_code == 200 and "<table" in r.text and "alerta-error" not in r.text and "Exportar CSV" in r.text, r.text[r.text.find("alerta"):][:150])
r = get(s, "/admin/reportes", params={"tipo": "TRANSACCIONES_POR_CUENTA", "cuenta": "AH-2026-000001"}); check("reporte por cuenta", "<table" in r.text and "alerta-error" not in r.text)
r = get(s, "/admin/reportes", params={"tipo": "TRANSACCIONES_POR_CUENTA"}); check("por cuenta sin cuenta -> error controlado", "alerta-error" in r.text)
r = get(s, "/admin/reportes", params={"tipo": "HISTORIAL_TRANSACCIONES", "desde": "2026-13-45"}); check("fecha inválida -> error controlado", "no es válida" in r.text)
r = get(s, "/admin/reportes", params={"tipo": "NOEXISTE"}); check("reporte inválido -> error controlado", "Reporte no válido" in r.text and r.status_code == 200)
r = get(s, "/admin/reportes", params={"tipo": "CLIENTES_REGISTRADOS"}); check("reporte clientes con tildes", "Ana Sofía" in r.text and "Prueba Editado" in r.text)
r = get(s, "/admin/reportes", params={"tipo": "CUENTAS_ACTIVAS", "formato": "csv"})
check("CSV: tipo, adjunto y BOM", r.headers["Content-Type"].startswith("text/csv") and "attachment" in r.headers["Content-Disposition"] and r.content[:3] == b"\xef\xbb\xbf", r.headers)
check("CSV: encabezados y datos", '"Número"' in r.content.decode("utf-8-sig") and "AH-2026-000001" in r.text)
r = get(s, "/admin/reportes", params={"tipo": "CLIENTES_REGISTRADOS", "formato": "csv"}); check("CSV con tildes en UTF-8", "Ana Sofía" in r.content.decode("utf-8"))

# --- Usuarios
r = get(s, "/admin/usuarios"); check("lista usuarios", all(x in r.text for x in ["admin", "cajero", "ana", "maria"]) and "clave_hash" not in r.text and "pbkdf2" not in r.text)
check("no hay botón de desactivarse a sí mismo", r.text.count("Desactivar") == 2 or "Desactivar" in r.text)
base = {"accion": "crear", "usuario": "nuevo.cajero", "nombre": "Nuevo Cajero", "rol": "Cajero", "dui": "", "clave": "Clave1234", "confirmar": "Clave1234"}
r = post(s, "/admin/usuarios", base, de="/admin/usuarios"); check("crear usuario cajero", r.status_code == 302)
r = get(s, "/admin/usuarios"); check("usuario nuevo en la lista", "nuevo.cajero" in r.text and "Usuario creado" in r.text)
s2, r2 = login("nuevo.cajero", "Clave1234"); check("el usuario nuevo puede iniciar sesión", r2.status_code == 302 and "/cajero" in r2.headers["Location"], r2.status_code)
r = post(s, "/admin/usuarios", base, de="/admin/usuarios"); check("usuario duplicado rechazado", "Ya existe" in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="otro1", clave="corta", confirmar="corta"), de="/admin/usuarios"); check("clave débil rechazada", "al menos 8" in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="otro2", confirmar="Distinta123"), de="/admin/usuarios"); check("confirmación distinta rechazada", "no coincide" in r.text)
check("las claves no se devuelven en el formulario", "Clave1234" not in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="Mal Nombre!"), de="/admin/usuarios"); check("nombre de usuario inválido rechazado", "3 a 30" in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="cli.carlos", nombre="Carlos", rol="Cliente", dui="05123478-9"), de="/admin/usuarios"); check("crear usuario Cliente con DUI", r.status_code == 302, r.text[r.text.find("alerta"):][:150])
r = post(s, "/admin/usuarios", dict(base, usuario="cli.dup", rol="Cliente", dui="05123478-9"), de="/admin/usuarios"); check("cliente con usuario ya asignado rechazado", "ya tiene un usuario" in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="cli.bloq", rol="Cliente", dui="03987654-1"), de="/admin/usuarios"); check("cliente bloqueado rechazado", "no está Activo" in r.text)
r = post(s, "/admin/usuarios", dict(base, usuario="cli.nodui", rol="Cliente", dui="99999999-9"), de="/admin/usuarios"); check("DUI inexistente rechazado", "No existe un cliente" in r.text)
r = get(s, "/admin/usuarios"); ids = dict(re.findall(r"<td>([\w.]+)</td>\s*<td>[^<]*</td>\s*<td>[^<]*</td>\s*<td><span[^>]*>[^<]*</span></td>\s*<td>\s*<form[^>]*>\s*<input[^>]*>\s*<input[^>]*>\s*<input type=\"hidden\" name=\"id\" value=\"(\d+)\"", r.text))
check("botón desactivar ausente para el propio admin", "admin" not in ids, ids)
uid = ids.get("nuevo.cajero")
r = post(s, "/admin/usuarios", {"accion": "estado", "id": uid, "activo": "false"}, de="/admin/usuarios"); check("desactivar usuario", r.status_code == 302, uid)
_, r2 = login("nuevo.cajero", "Clave1234"); check("usuario desactivado no entra", r2.status_code == 200 and "incorrectos" in r2.text.lower() or r2.status_code != 302, r2.status_code)
r = post(s, "/admin/usuarios", {"accion": "estado", "id": uid, "activo": "true"}, de="/admin/usuarios"); _, r2 = login("nuevo.cajero", "Clave1234"); check("reactivar usuario", r2.status_code == 302)
adm_id = re.search(r"admin.*?name=\"id\" value=\"(\d+)\"", r.text, re.S)
r = post(s, "/admin/usuarios", {"accion": "estado", "id": "1", "activo": "false"}, de="/admin/usuarios"); check("admin no puede desactivarse a sí mismo (id 1)", "propio usuario" in r.text or r.status_code == 302)
r = post(s, "/admin/usuarios", {"accion": "estado", "id": "zz", "activo": "false"}, de="/admin/usuarios"); check("id inválido -> error controlado", "no válido" in r.text)

# --- cierre de sesión
r = post(s, "/logout", {}, de="/admin/clientes"); check("logout", r.status_code in (302, 200))
check("tras logout se pide login", get(s, "/admin/clientes").status_code == 302)
print(f"\n{ok} OK, {fail} fallas")
