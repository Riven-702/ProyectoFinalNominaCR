package Presentacion;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import javax.swing.*;
import Entidades.Usuario;
import Excepciones.AutenticacionFallidaException;
import Logica.AutenticacionService;

/**
 * Pantalla de inicio de sesión (capa de PRESENTACIÓN).
 *
 * RESUMEN: esta ventana NO valida contraseñas ni cuenta intentos por sí
 * misma; solo recoge lo que el usuario escribió y se lo pasa a
 * Logica.AutenticacionService. Si la lógica lanza una excepción, esta
 * pantalla únicamente la captura y muestra un JOptionPane con el mensaje.
 * Así se cumple "la ventana no contiene reglas de negocio".
 */
public class LoginFrame extends JFrame {

    private final JTextField campoUsuario = new JTextField(15);
    private final JPasswordField campoContrasena = new JPasswordField(15);
    private final AutenticacionService servicioAuth;

    public LoginFrame(AutenticacionService servicioAuth) {
        this.servicioAuth = servicioAuth;
        construirInterfaz();
    }

    private void construirInterfaz() {
        setTitle("Sistema de Nómina - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(320, 200);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        panel.add(campoUsuario, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        panel.add(campoContrasena, gbc);

        JButton botonIngresar = new JButton("Ingresar");
        botonIngresar.addActionListener(this::alPresionarIngresar);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(botonIngresar, gbc);

        add(panel);
    }

    private void alPresionarIngresar(ActionEvent evento) {
        String username = campoUsuario.getText().trim();
        String password = new String(campoContrasena.getPassword());

        try {
            Usuario u = servicioAuth.autenticar(username, password);
            JOptionPane.showMessageDialog(this, "Bienvenido, " + u.getNombreCompleto());
            new MenuPrincipalFrame(u).setVisible(true);
            dispose();
        } catch (AutenticacionFallidaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error de acceso", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error técnico al leer los usuarios del sistema: " + e.getMessage(),
                "Error de archivo", JOptionPane.ERROR_MESSAGE);
        }
    }
}
