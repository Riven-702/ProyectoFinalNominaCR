package Entidades;

/**
 * Representa un usuario que puede iniciar sesión en el sistema.
 *
 * RESUMEN: extiende el mismo concepto de la clase Usuario de la
 * arquitectura de referencia (id, username, password, rol + limpiar() +
 * toString()), pero heredando de Persona para reutilizar cedula/nombre/
 * apellidos/correo y así cumplir el requisito de herencia del proyecto.
 */
public class Usuario extends Persona {

    private String username;
    private String password;
    private String rol; // ADMIN, PLANILLA, etc.

    public Usuario() {
        limpiar();
    }

    public Usuario(String cedula, String nombre, String apellidos, String correo,
                    String username, String password, String rol) {
        limpiar();
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    @Override
    public final void limpiar() {
        this.id = 0;
        this.cedula = "";
        this.nombre = "";
        this.apellidos = "";
        this.correo = "";
        this.username = "";
        this.password = "";
        this.rol = "";
    }

    @Override
    public String descripcion() {
        return "Usuario: " + username + " (" + rol + ")";
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", username=" + username + ", rol=" + rol + "}";
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
