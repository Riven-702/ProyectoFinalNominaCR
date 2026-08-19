package Presentacion;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import AccesoDatos.archivo.EmpleadoDAO;
import Entidades.Empleado;
import Excepciones.DatosInvalidosException;
import Utilidades.ValidadorUtil;

/**
 * Pantalla de gestión de empleados: registrar, consultar, modificar y
 * eliminar.
 *
 * RESUMEN: toda validación de formato se delega a Utilidades.ValidadorUtil
 * y toda persistencia se delega a AccesoDatos.archivo.EmpleadoDAO (que
 * implementa AccesoDatos.contratos.IRepositorio<Empleado>: crear, listar,
 * actualizar, eliminarPorId). Esta clase solo arma la interfaz, lee lo que
 * el usuario escribió, y reacciona a las excepciones mostrando mensajes.
 * Ningún cálculo de nómina ocurre aquí.
 */
public class GestionEmpleadosFrame extends JFrame {

    private EmpleadoDAO empleadoDAO;

    private final JTextField campoCedula = new JTextField(12);
    private final JTextField campoNombre = new JTextField(12);
    private final JTextField campoApellidos = new JTextField(12);
    private final JTextField campoCorreo = new JTextField(12);
    private final JTextField campoPuesto = new JTextField(12);
    private final JTextField campoSalario = new JTextField(12);

    private final DefaultTableModel modeloTabla =
        new DefaultTableModel(new Object[]{"Id", "Cédula", "Nombre", "Puesto", "Salario Base"}, 0);
    private final JTable tabla = new JTable(modeloTabla);

    private int idSeleccionado = 0; // id técnico del empleado actualmente cargado en el formulario

    public GestionEmpleadosFrame() {
        setTitle("Gestión de Empleados");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);
        try {
            empleadoDAO = new EmpleadoDAO();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo inicializar el acceso a datos: " + e.getMessage());
        }
        construirInterfaz();
        cargarTabla();
    }

    private void construirInterfaz() {
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 5, 5));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del empleado"));
        panelFormulario.add(new JLabel("Cédula:"));
        panelFormulario.add(campoCedula);
        panelFormulario.add(new JLabel("Nombre:"));
        panelFormulario.add(campoNombre);
        panelFormulario.add(new JLabel("Apellidos:"));
        panelFormulario.add(campoApellidos);
        panelFormulario.add(new JLabel("Correo:"));
        panelFormulario.add(campoCorreo);
        panelFormulario.add(new JLabel("Puesto:"));
        panelFormulario.add(campoPuesto);
        panelFormulario.add(new JLabel("Salario base:"));
        panelFormulario.add(campoSalario);

        JPanel panelBotones = new JPanel();
        JButton botonRegistrar = new JButton("Registrar");
        JButton botonModificar = new JButton("Modificar");
        JButton botonEliminar = new JButton("Eliminar");
        JButton botonLimpiar = new JButton("Limpiar");

        botonRegistrar.addActionListener(e -> alRegistrar());
        botonModificar.addActionListener(e -> alModificar());
        botonEliminar.addActionListener(e -> alEliminar());
        botonLimpiar.addActionListener(e -> limpiarCampos());

        panelBotones.add(botonRegistrar);
        panelBotones.add(botonModificar);
        panelBotones.add(botonEliminar);
        panelBotones.add(botonLimpiar);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        tabla.getSelectionModel().addListSelectionListener(e -> cargarSeleccionEnFormulario());

        setLayout(new BorderLayout());
        add(panelSuperior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    /** Lee y valida el formulario; lanza DatosInvalidosException si algo está mal. */
    private Empleado leerFormularioComoEmpleado() throws DatosInvalidosException {
        String cedula = campoCedula.getText().trim();
        String nombre = campoNombre.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        String correo = campoCorreo.getText().trim();
        String puesto = campoPuesto.getText().trim();
        String salarioTexto = campoSalario.getText().trim();

        ValidadorUtil.validarCedula(cedula);
        ValidadorUtil.validarTextoNoVacio(nombre, "Nombre");
        ValidadorUtil.validarTextoNoVacio(apellidos, "Apellidos");
        ValidadorUtil.validarCorreo(correo);
        ValidadorUtil.validarTextoNoVacio(puesto, "Puesto");
        double salario = ValidadorUtil.validarNumeroPositivo(salarioTexto, "Salario base");

        Empleado emp = new Empleado(cedula, nombre, apellidos, correo, puesto, salario);
        emp.setId(idSeleccionado); // 0 si es un registro nuevo; > 0 si se está modificando
        return emp;
    }

    private void alRegistrar() {
        try {
            Empleado nuevo = leerFormularioComoEmpleado();
            nuevo.setId(0); // fuerza a que sea un registro nuevo (IdControl le asigna el id)
            empleadoDAO.crear(nuevo);
            JOptionPane.showMessageDialog(this, "Empleado registrado con éxito.");
            limpiarCampos();
            cargarTabla();
        } catch (DatosInvalidosException | IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alModificar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un empleado de la tabla.");
            return;
        }
        try {
            Empleado modificado = leerFormularioComoEmpleado();
            empleadoDAO.actualizar(modificado);
            JOptionPane.showMessageDialog(this, "Empleado modificado con éxito.");
            limpiarCampos();
            cargarTabla();
        } catch (DatosInvalidosException | IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alEliminar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un empleado de la tabla.");
            return;
        }
        try {
            empleadoDAO.eliminarPorId(idSeleccionado);
            JOptionPane.showMessageDialog(this, "Empleado eliminado.");
            limpiarCampos();
            cargarTabla();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        try {
            List<Empleado> lista = new ArrayList<>();
            empleadoDAO.listar(lista);
            for (Empleado e : lista) {
                modeloTabla.addRow(new Object[]{
                    e.getId(), e.getCedula(), e.getNombreCompleto(), e.getPuesto(), e.getSalarioBase()
                });
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "No se pudo cargar la lista de empleados: " + e.getMessage(),
                "Error de archivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        String cedula = (String) modeloTabla.getValueAt(fila, 1);
        try {
            Empleado e = empleadoDAO.buscarPorCedula(cedula);
            campoCedula.setText(e.getCedula());
            campoNombre.setText(e.getNombre());
            campoApellidos.setText(e.getApellidos());
            campoCorreo.setText(e.getCorreo());
            campoPuesto.setText(e.getPuesto());
            campoSalario.setText(String.valueOf(e.getSalarioBase()));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos() {
        idSeleccionado = 0;
        campoCedula.setText("");
        campoNombre.setText("");
        campoApellidos.setText("");
        campoCorreo.setText("");
        campoPuesto.setText("");
        campoSalario.setText("");
    }
}
