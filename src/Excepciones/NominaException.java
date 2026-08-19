package Excepciones;

/**
 * Se lanza ante errores propios del CÁLCULO de nómina (ej. salario base
 * negativo o cero, horas extra negativas, empleado inactivo).
 *
 * RESUMEN: separa los errores "de negocio" (reglas de la nómina, lanzados
 * por Logica.CalculoBase/CalculoNominaCR) de los errores "técnicos de
 * archivo" (ArchivoInvalidoException), para poder mostrar mensajes
 * distintos y más claros según el tipo de problema.
 */
public class NominaException extends Exception {
    public NominaException(String mensaje) {
        super(mensaje);
    }
}
