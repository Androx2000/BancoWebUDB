package sv.udb.banco.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Cliente del Banco Académico UDB (tabla cliente).
 */
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String codigo;
    private String dui;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;
    private String direccion;
    private EstadoCliente estado = EstadoCliente.ACTIVO;
    private LocalDate fechaRegistro = LocalDate.now();

    public Cliente() { }

    public Cliente(String dui, String nombres, String apellidos,
                   String telefono, String correo, String direccion) {
        this.dui = dui;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDui() { return dui; }
    public void setDui(String dui) { this.dui = dui; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public EstadoCliente getEstado() { return estado; }
    public void setEstado(EstadoCliente estado) { this.estado = estado; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    /** Dos objetos Cliente son el mismo cliente si tienen el mismo id de la base de datos. */
    @Override
    public boolean equals(Object o) {
        return o instanceof Cliente c && c.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** Así se muestra el cliente dentro de los JComboBox. */
    @Override
    public String toString() {
        return dui + " - " + getNombreCompleto();
    }
}
