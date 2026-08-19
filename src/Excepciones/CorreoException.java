package Excepciones;

/**
 * Se lanza cuando falla el envío de correo con JavaMail: sin conexión,
 * credenciales inválidas o dirección de destino inexistente/mal formada.
 *
 * RESUMEN: envuelve la MessagingException técnica de JavaMail para que el
 * resto del sistema maneje un solo tipo de error "de correo".
 */
public class CorreoException extends Exception {
    public CorreoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
    public CorreoException(String mensaje) {
        super(mensaje);
    }
}
