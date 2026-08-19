package Excepciones;

/**
 * Se lanza cuando el login falla: usuario inexistente, contraseña
 * incorrecta o usuario bloqueado por intentos fallidos.
 *
 * RESUMEN: no necesita heredar de IOException porque AutenticacionService
 * (capa Logica) no implementa IRepositorio; es una excepción de negocio
 * pura, capturada en Presentacion.LoginFrame para mostrar un mensaje.
 */
public class AutenticacionFallidaException extends Exception {
    public AutenticacionFallidaException(String mensaje) {
        super(mensaje);
    }
}
