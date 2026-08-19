package Excepciones;

/**
 * Se lanza cuando los datos ingresados por el usuario en un formulario no
 * son válidos (campos vacíos, formatos numéricos incorrectos, correo mal
 * escrito). La usa Utilidades.ValidadorUtil antes de intentar guardar nada.
 */
public class DatosInvalidosException extends Exception {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
