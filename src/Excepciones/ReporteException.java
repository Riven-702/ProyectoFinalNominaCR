package Excepciones;

/**
 * Se lanza cuando falla la generación del PDF con iText (permiso de disco
 * insuficiente, ruta inválida, error interno de la librería).
 *
 * RESUMEN: envuelve la excepción técnica de iText en una excepción propia
 * del dominio para que Presentacion no dependa de saber qué biblioteca
 * externa se usó para generar el PDF (bajo acoplamiento).
 */
public class ReporteException extends Exception {
    public ReporteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
    public ReporteException(String mensaje) {
        super(mensaje);
    }
}
