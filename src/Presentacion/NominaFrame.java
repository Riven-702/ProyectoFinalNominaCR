package Presentacion;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import AccesoDatos.archivo.DetalleNominaDAO;
import AccesoDatos.archivo.EmpleadoDAO;
import Entidades.DetalleNomina;
import Entidades.Empleado;
import Excepciones.NominaException;
import Excepciones.ReporteException;
import Logica.CalculoNominaCR;
import Logica.contratos.IGeneradorReporte;
import Reportes.GeneradorReportePDF;

/**
 * Pantalla sencilla de cálculo de nómina.
 *
 * La interfaz únicamente recoge datos y delega el cálculo a Logica.
 * No contiene fórmulas de nómina.
 */
public class NominaFrame extends JFrame {

    private EmpleadoDAO empleadoDAO;
    private DetalleNominaDAO detalleNominaDAO;

    private final CalculoNominaCR calculador = new CalculoNominaCR();
    private final IGeneradorReporte generadorPDF = new GeneradorReportePDF();

    private final JComboBox<String> comboEmpleados = new JComboBox<>();
    private final JTextField campoPeriodo = new JTextField("2026-08", 8);
    private final JTextArea areaResultado = new JTextArea(16, 48);

    private DetalleNomina ultimoDetalle;
    private Empleado ultimoEmpleado;

    public NominaFrame() {
        setTitle("Nómina CCSS");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(680, 560);
        setLocationRelativeTo(null);

        try {
            empleadoDAO = new EmpleadoDAO();
            detalleNominaDAO = new DetalleNominaDAO();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo inicializar el acceso a datos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        construirInterfaz();
        cargarEmpleados();
    }

    private void construirInterfaz() {
        JPanel datos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datos.setBorder(BorderFactory.createTitledBorder("Datos de la nómina"));
        datos.add(new JLabel("Empleado:"));
        datos.add(comboEmpleados);
        datos.add(new JLabel("Período (AAAA-MM):"));
        datos.add(campoPeriodo);

        JButton calcular = new JButton("Calcular nómina");
        JButton colilla = new JButton("Reporte trabajador PDF");
        JButton patrono = new JButton("Reporte patrono PDF");

        calcular.addActionListener(e -> alCalcular());
        colilla.addActionListener(e -> alReporteTrabajador());
        patrono.addActionListener(e -> alReportePatrono());

        JPanel botones = new JPanel();
        botones.add(calcular);
        botones.add(colilla);
        botones.add(patrono);

        areaResultado.setEditable(false);
        areaResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        setLayout(new BorderLayout(8, 8));
        add(datos, BorderLayout.NORTH);
        add(new JScrollPane(areaResultado), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void cargarEmpleados() {
        try {
            List<Empleado> lista = new ArrayList<>();
            empleadoDAO.listar(lista);
            comboEmpleados.removeAllItems();

            for (Empleado e : lista) {
                if (e.isActivo()) {
                    comboEmpleados.addItem(
                            e.getCedula() + " - " + e.getNombreCompleto());
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String obtenerCedulaSeleccionada() {
        String seleccion = (String) comboEmpleados.getSelectedItem();
        if (seleccion == null) return null;
        return seleccion.split(" - ", 2)[0];
    }

    private void alCalcular() {
        String cedula = obtenerCedulaSeleccionada();
        String periodo = campoPeriodo.getText().trim();

        if (cedula == null || periodo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un empleado e indique el período.");
            return;
        }

        try {
            Empleado empleado = empleadoDAO.buscarPorCedula(cedula);
            DetalleNomina detalle = calculador.calcular(empleado, periodo);

            detalle.setId(0);
            detalleNominaDAO.crear(detalle);

            ultimoEmpleado = empleado;
            ultimoDetalle = detalle;

            mostrarResultado(empleado, detalle);

        } catch (IOException | NominaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarResultado(Empleado empleado, DetalleNomina d) {
        StringBuilder sb = new StringBuilder();

        sb.append("===============================================\n");
        sb.append("             NÓMINA CCSS - TRABAJADOR\n");
        sb.append("===============================================\n");
        sb.append("Empleado: ").append(empleado.getNombreCompleto()).append("\n");
        sb.append("Cédula:   ").append(empleado.getCedula()).append("\n");
        sb.append("Período:  ").append(d.getPeriodo()).append("\n\n");

        sb.append(String.format("Salario bruto                 ₡%,.2f%n",
                d.getSalarioBruto()));
        sb.append("-----------------------------------------------\n");
        sb.append(String.format("CCSS - SEM 5,50%%              ₡%,.2f%n",
                d.getDeduccionCcssSem()));
        sb.append(String.format("CCSS - IVM 4,33%%              ₡%,.2f%n",
                d.getDeduccionCcssIvm()));
        sb.append(String.format("Banco Popular 1,00%%           ₡%,.2f%n",
                d.getDeduccionBancoPopular()));
        sb.append("-----------------------------------------------\n");
        sb.append(String.format("Total deducciones 10,83%%      ₡%,.2f%n",
                d.getTotalDeduccionesTrabajador()));
        sb.append(String.format("SALARIO NETO                  ₡%,.2f%n",
                d.getSalarioNeto()));
        sb.append("\n");
        sb.append("Impuesto sobre la renta: omitido\n");
        sb.append("Horas extra y feriados: omitidos\n");

        areaResultado.setText(sb.toString());
    }

    private void alReporteTrabajador() {
        if (ultimoEmpleado == null || ultimoDetalle == null) {
            JOptionPane.showMessageDialog(this, "Primero calcule una nómina.");
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File(
                "reporte_trabajador_" + ultimoEmpleado.getCedula() + ".pdf"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            String ruta = generadorPDF.generarColillaEmpleado(
                    ultimoEmpleado, ultimoDetalle,
                    selector.getSelectedFile().getAbsolutePath());

            JOptionPane.showMessageDialog(this, "Reporte generado en:\n" + ruta);
        } catch (ReporteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Error al generar reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alReportePatrono() {
        if (ultimoEmpleado == null || ultimoDetalle == null) {
            JOptionPane.showMessageDialog(this, "Primero calcule una nómina.");
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File(
                "reporte_patrono_" + ultimoEmpleado.getCedula() + ".pdf"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            String ruta = generadorPDF.generarResumenPatrono(
                    new Entidades.Nomina(ultimoDetalle.getPeriodo()) {{
                        agregarDetalle(ultimoDetalle);
                    }},
                    selector.getSelectedFile().getAbsolutePath());

            JOptionPane.showMessageDialog(this, "Reporte generado en:\n" + ruta);
        } catch (ReporteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Error al generar reporte", JOptionPane.ERROR_MESSAGE);
        }
    }
}
