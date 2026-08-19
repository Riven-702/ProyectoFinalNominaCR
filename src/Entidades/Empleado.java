package Entidades;

/**
 * Representa a un empleado de la empresa.
 *
 * RESUMEN: hereda id/cedula/nombre/apellidos/correo de Persona y agrega los
 * datos propios para calcular nómina. El constructor vacío llama a
 * limpiar() (igual que Usuario.java en la arquitectura de referencia), y
 * AccesoDatos.archivo.EmpleadoDAO usa exactamente ese constructor vacío en
 * crearVacio() para poder rellenar el objeto con llenarDesdeLinea(...).
 */
public class Empleado extends Persona {

    private String puesto;
    private double salarioBase;
    private double horasExtra; // horas extra trabajadas en el período a liquidar
    private boolean activo;

    public Empleado() {
        limpiar();
    }

    public Empleado(String cedula, String nombre, String apellidos, String correo,
                     String puesto, double salarioBase) {
        limpiar();
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.puesto = puesto;
        this.salarioBase = salarioBase;
    }

    @Override
    public final void limpiar() {
        this.id = 0;
        this.cedula = "";
        this.nombre = "";
        this.apellidos = "";
        this.correo = "";
        this.puesto = "";
        this.salarioBase = 0;
        this.horasExtra = 0;
        this.activo = true;
    }

    @Override
    public String descripcion() {
        return "Empleado: " + getNombreCompleto() + " (" + puesto + ")";
    }

    @Override
    public String toString() {
        return "Empleado{id=" + id + ", cedula=" + cedula + ", nombre=" + getNombreCompleto()
                + ", puesto=" + puesto + ", salarioBase=" + salarioBase
                + ", horasExtra=" + horasExtra + ", activo=" + activo + "}";
    }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public double getSalarioBase() { return salarioBase; }
    public void setSalarioBase(double salarioBase) { this.salarioBase = salarioBase; }

    public double getHorasExtra() { return horasExtra; }
    public void setHorasExtra(double horasExtra) { this.horasExtra = horasExtra; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
