package Logica;

import AccesoDatos.archivo.UsuarioDAO;
import Entidades.Usuario;
import Excepciones.AutenticacionFallidaException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Contiene la lógica de autenticación: valida credenciales contra
 * AccesoDatos.archivo.UsuarioDAO y controla los intentos fallidos por
 * usuario (bloqueo tras 3).
 *
 * RESUMEN: es la capa de LÓGICA para el login; Presentacion.LoginFrame solo
 * llama a autenticar(...) y reacciona a si lanza excepción o no. Aquí vive
 * la regla de negocio de "3 intentos y bloqueo", no en el botón de la
 * ventana.
 *
 * NOTA: UsuarioDAO.buscarPorUsername puede lanzar Excepciones.
 * ArchivoInvalidoException, que -por diseño- ES-A IOException (ver Javadoc
 * de ArchivoInvalidoException), así que este método puede simplemente
 * declarar "throws IOException" y seguir siendo compatible con esa jerarquía.
 */
public class AutenticacionService {

    private static final int MAX_INTENTOS = 3;

    private final UsuarioDAO usuarioDAO;
    private final Map<String, Integer> intentosFallidos = new HashMap<>();
    private final Map<String, Boolean> usuariosBloqueados = new HashMap<>();

    public AutenticacionService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario autenticar(String username, String password)
            throws AutenticacionFallidaException, IOException {

        if (Boolean.TRUE.equals(usuariosBloqueados.get(username))) {
            throw new AutenticacionFallidaException(
                "Usuario bloqueado por demasiados intentos fallidos. Contacte al administrador.");
        }

        Usuario u;
        try {
            u = usuarioDAO.buscarPorUsername(username);
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("no encontrado")) {
                registrarIntentoFallido(username);
                throw new AutenticacionFallidaException("Usuario o contraseña incorrectos.");
            }
            throw e; // error real de archivo corrupto/inexistente: se propaga
        }

        if (!u.getPassword().equals(password)) {
            registrarIntentoFallido(username);
            throw new AutenticacionFallidaException("Usuario o contraseña incorrectos.");
        }

        intentosFallidos.put(username, 0); // login exitoso: se reinicia el contador
        return u;
    }

    private void registrarIntentoFallido(String username) {
        int intentos = intentosFallidos.getOrDefault(username, 0) + 1;
        intentosFallidos.put(username, intentos);
        if (intentos >= MAX_INTENTOS) {
            usuariosBloqueados.put(username, true);
        }
    }
}
