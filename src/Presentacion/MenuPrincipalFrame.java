package Presentacion;

import java.awt.*;
import javax.swing.*;
import Entidades.Usuario;

/**
 * Menú principal luego de iniciar sesión con éxito.
 *
 * RESUMEN: solo dirige a las otras pantallas (gestión de empleados, nómina).
 * No contiene ninguna regla de negocio, es puro enrutamiento de la interfaz.
 */
public class MenuPrincipalFrame extends JFrame {

    public MenuPrincipalFrame(Usuario usuarioActivo) {
        setTitle("Sistema de Nómina - Menú Principal (" + usuarioActivo.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton botonEmpleados = new JButton("Gestión de Empleados");
        botonEmpleados.addActionListener(e -> new GestionEmpleadosFrame().setVisible(true));

        JButton botonNomina = new JButton("Generar Nómina");
        botonNomina.addActionListener(e -> new NominaFrame().setVisible(true));

        JButton botonSalir = new JButton("Salir");
        botonSalir.addActionListener(e -> System.exit(0));

        panel.add(botonEmpleados);
        panel.add(botonNomina);
        panel.add(botonSalir);

        add(panel);
    }
}
