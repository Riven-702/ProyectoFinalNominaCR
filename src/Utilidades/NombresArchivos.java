package Utilidades;

/**
 * Centraliza los nombres/rutas de los archivos de datos del sistema.
 *
 * RESUMEN: en vez de escribir "data/empleados.txt" como texto suelto en
 * cada DAO, todos los archivos se referencian desde este enum. Si un día
 * cambia la ubicación de los archivos, se edita en un solo lugar. Sigue
 * exactamente el mismo patrón que Utilidades.NombresArchivos de la
 * arquitectura de referencia (Semana11_Arquitectura).
 */
public enum NombresArchivos {

    ID_CONTROL("data/id_control.txt"),
    USUARIOS("data/usuarios.txt"),
    EMPLEADOS("data/empleados.txt"),
    DETALLES_NOMINA("data/detalles_nomina.txt");

    private final String nombreArchivo;

    NombresArchivos(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getNombreArchivo() {
        return this.nombreArchivo;
    }
}
