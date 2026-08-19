package Utilidades;

import java.util.regex.Pattern;
import Excepciones.DatosInvalidosException;

/**
 * Agrupa validaciones reutilizables de datos de entrada (formularios Swing).
 *
 * RESUMEN: "No confíen en que el usuario escribe bien: valídenlo todo" dice
 * el enunciado. Se centralizan aquí como métodos estáticos que lanzan
 * DatosInvalidosException con un mensaje claro; la pantalla solo captura y
 * muestra ese mensaje en un JOptionPane.
 */
public class ValidadorUtil {

    private static final Pattern PATRON_CORREO =
        Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PATRON_CEDULA =
        Pattern.compile("^\\d{9,12}$");

    public static void validarTextoNoVacio(String valor, String nombreCampo) throws DatosInvalidosException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' no puede estar vacío.");
        }
    }

    public static void validarCedula(String cedula) throws DatosInvalidosException {
        validarTextoNoVacio(cedula, "Cédula");
        if (!PATRON_CEDULA.matcher(cedula.trim()).matches()) {
            throw new DatosInvalidosException("La cédula debe contener solo números (9 a 12 dígitos).");
        }
    }

    public static void validarCorreo(String correo) throws DatosInvalidosException {
        validarTextoNoVacio(correo, "Correo");
        if (!PATRON_CORREO.matcher(correo.trim()).matches()) {
            throw new DatosInvalidosException("El correo electrónico no tiene un formato válido.");
        }
    }

    public static double validarNumeroPositivo(String valor, String nombreCampo) throws DatosInvalidosException {
        validarTextoNoVacio(valor, nombreCampo);
        double numero;
        try {
            numero = Double.parseDouble(valor.trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' debe ser un número válido.");
        }
        if (numero < 0) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' no puede ser negativo.");
        }
        return numero;
    }
}
