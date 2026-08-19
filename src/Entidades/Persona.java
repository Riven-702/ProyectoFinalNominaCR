package Entidades;

/**
 * Clase abstracta que representa a cualquier persona del sistema.
 * Sigue el mismo patrón de la entidad Usuario de la arquitectura de
 * referencia (id interno + limpiar() + toString()), pero como clase
 * abstracta porque Empleado y Usuario comparten estos campos comunes.
 *
 * RESUMEN: "id" es un identificador TÉCNICO autonumérico (lo asigna
 * AccesoDatos.base.IdControl al crear el registro; lo usan crear()/
 * cargarPorId() de ArchivoDAO<T>). "cedula" es el identificador DE NEGOCIO
 * (el número de cédula real de la persona), que se usa para búsquedas y
 * reglas de unicidad en las pantallas. Ambos coexisten a propósito.
 *
 * No se puede instanciar directamente ("new Persona()" no es válido): solo
 * sirve para que Empleado y Usuario hereden estos atributos.
 */
public abstract class Persona {

    protected int id;
    protected String cedula;
    protected String nombre;
    protected String apellidos;
    protected String correo;

    protected Persona() {
        // Las subclases son las que llaman a su propio limpiar() en su
        // constructor vacío (no se llama aquí para evitar el problema clásico
        // de invocar un método sobrescribible desde el constructor del padre).
    }

    /**
     * Reinicia todos los atributos a su valor por defecto.
     * RESUMEN: cada subclase la implementa reseteando SUS propios campos y
     * también los heredados de Persona (id, cedula, nombre, apellidos, correo).
     */
    public abstract void limpiar();

    /** Cada subclase decide cómo se describe (usado también en toString()). */
    public abstract String descripcion();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }
}
