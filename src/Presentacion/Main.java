package Presentacion;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import AccesoDatos.archivo.UsuarioDAO;
import Logica.AutenticacionService;

/**
 * Punto de entrada del sistema. Igual que Presentacion.Main de la
 * arquitectura de referencia, es la única clase con el método main().
 *
 * RESUMEN: arma las dependencias necesarias (UsuarioDAO -> AutenticacionService)
 * y abre la ventana de Login. Se usa SwingUtilities.invokeLater porque toda
 * interfaz Swing debe crearse y modificarse en el "hilo de eventos" (Event
 * Dispatch Thread), no en el hilo principal.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UsuarioDAO usuarioDAO = new UsuarioDAO();
                AutenticacionService servicioAuth = new AutenticacionService(usuarioDAO);
                new LoginFrame(servicioAuth).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                    "No se pudo iniciar el sistema: " + e.getMessage(),
                    "Error crítico", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
