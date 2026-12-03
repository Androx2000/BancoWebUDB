package sv.udb.banco.modelo;

import java.io.Serializable;

/**
 * Usuario que inicia sesión en el sistema web (tabla usuario).
 * Se guarda en la sesión HTTP después del login, sin el hash de la clave.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String usuario;
    private String claveHash;
    private String nombre;
    private Rol rol;
    /** Solo para el rol Cliente: el cliente del banco al que pertenece. */
    private Integer idCliente;
    private boolean activo = true;

    public Usuario() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return usuario + " (" + rol + ")";
    }
}
