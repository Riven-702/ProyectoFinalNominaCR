package Reportes;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.FileOutputStream;

import Entidades.DetalleNomina;
import Entidades.Empleado;
import Entidades.Nomina;
import Excepciones.ReporteException;
import Logica.contratos.IGeneradorReporte;

/**
 * Genera los dos reportes PDF solicitados:
 * 1. Reporte del trabajador.
 * 2. Reporte patronal del empleado.
 *
 * No incluye horas extra, feriados ni impuesto sobre la renta.
 */
public class GeneradorReportePDF implements IGeneradorReporte {

    @Override
    public String generarColillaEmpleado(
            Empleado empleado,
            DetalleNomina detalle,
            String rutaDestino) throws ReporteException {

        Document documento = new Document();

        try {
            PdfWriter.getInstance(documento, new FileOutputStream(rutaDestino));
            documento.open();

            agregarTitulo(documento, "Reporte de Salario - Trabajador");

            documento.add(new Paragraph("Empleado: " + empleado.getNombreCompleto()));
            documento.add(new Paragraph("Cédula: " + empleado.getCedula()));
            documento.add(new Paragraph("Puesto: " + empleado.getPuesto()));
            documento.add(new Paragraph("Período: " + detalle.getPeriodo()));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(100);

            agregarFila(tabla, "Salario bruto", detalle.getSalarioBruto());
            agregarFila(tabla, "CCSS - SEM 5,50%", -detalle.getDeduccionCcssSem());
            agregarFila(tabla, "CCSS - IVM 4,33%", -detalle.getDeduccionCcssIvm());
            agregarFila(tabla, "Banco Popular 1,00%", -detalle.getDeduccionBancoPopular());
            agregarFila(tabla, "Total deducciones 10,83%",
                    -detalle.getTotalDeduccionesTrabajador());
            agregarFila(tabla, "SALARIO NETO", detalle.getSalarioNeto());

            documento.add(tabla);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(
                    "Conceptos omitidos: horas extra, feriados e impuesto sobre la renta."));

            documento.close();
            return rutaDestino;

        } catch (DocumentException | java.io.IOException e) {
            throw new ReporteException(
                    "No se pudo generar el reporte del trabajador.", e);
        } finally {
            if (documento.isOpen()) documento.close();
        }
    }

    @Override
    public String generarResumenPatrono(
            Nomina nomina,
            String rutaDestino) throws ReporteException {

        Document documento = new Document();

        try {
            PdfWriter.getInstance(documento, new FileOutputStream(rutaDestino));
            documento.open();

            agregarTitulo(documento,
                    "Reporte Patronal - Costo del Empleado");

            documento.add(new Paragraph(
                    "Período: " + nomina.getPeriodo()));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(100);

            for (DetalleNomina d : nomina.getDetalles()) {
                agregarFila(tabla, "Cédula del empleado", d.getCedulaEmpleado());
                agregarFila(tabla, "Salario bruto", d.getSalarioBruto());
                agregarFila(tabla, "Cargas patronales 26,83%",
                        d.getAportePatronalTotal());
                agregarFila(tabla, "COSTO TOTAL PARA EL PATRONO",
                        d.getSalarioBruto() + d.getAportePatronalTotal());
            }

            documento.add(tabla);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph(
                    "La carga patronal se presenta como un único porcentaje de 26,83%, "
                    + "según el alcance definido para este programa."));

            documento.close();
            return rutaDestino;

        } catch (DocumentException | java.io.IOException e) {
            throw new ReporteException(
                    "No se pudo generar el reporte patronal.", e);
        } finally {
            if (documento.isOpen()) documento.close();
        }
    }

    private void agregarTitulo(Document documento, String texto)
            throws DocumentException {
        Font tituloFont = new Font(
                Font.HELVETICA, 16, Font.BOLD);

        Paragraph titulo = new Paragraph(texto, tituloFont);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);
        documento.add(new Paragraph(" "));
    }

    private void agregarFila(PdfPTable tabla, String etiqueta, double monto) {
        tabla.addCell(new PdfPCell(new Phrase(etiqueta)));
        tabla.addCell(new PdfPCell(new Phrase(
                String.format("₡%,.2f", monto))));
    }

    private void agregarFila(PdfPTable tabla, String etiqueta, String valor) {
        tabla.addCell(new PdfPCell(new Phrase(etiqueta)));
        tabla.addCell(new PdfPCell(new Phrase(valor)));
    }
}
