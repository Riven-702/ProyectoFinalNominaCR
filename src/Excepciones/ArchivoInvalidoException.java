package Excepciones;

import java.io.IOException;

/**
 * Se lanza cuando un archivo de datos (empleados, usuarios, detalles de
 * nómina) no existe, no se puede leer/escribir, o su contenido no cumple el
 * formato esperado (ej. una línea con menos campos de los que debería tener).
 *
 * RESUMEN / DECISIÓN DE DISEÑO IMPORTANTE: esta clase EXTIENDE IOException
 * (no Exception directamente). Esto es necesario porque la interfaz
 * AccesoDatos.contratos.IRepositorio<T> (dada en la arquitectura de
 * referencia del curso) declara todos sus métodos con "throws IOException".
 * En Java, una clase que implementa una interfaz solo puede lanzar el tipo
 * de excepción declarado o una SUBCLASE de ese tipo. Al heredar de
 * IOException, ArchivoInvalidoException sigue siendo 100% compatible con
 * IRepositorio, pero conserva su propio nombre y mensaje descriptivo, y
 * quien quiera capturarla específicamente puede hacer
 * "catch (ArchivoInvalidoException e)" en vez de un IOException genérico.
 */
public class ArchivoInvalidoException extends IOException {
    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
    public ArchivoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
