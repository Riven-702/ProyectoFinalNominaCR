package Entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa la planilla completa de un período (conjunto de
 * DetalleNomina de varios empleados), usada para el reporte del patrono.
 *
 * RESUMEN: es un simple contenedor en memoria (composición: Nomina TIENE
 * una lista de DetalleNomina); no se persiste directamente por sí sola
 * -cada DetalleNomina sí se persiste individualmente mediante
 * AccesoDatos.archivo.DetalleNominaDAO- sino que se arma "al vuelo" leyendo
 * los detalles de un período para generar el resumen en PDF.
 */
public class Nomina {

    private String periodo;
    private List<DetalleNomina> detalles;

    public Nomina(String periodo) {
        this.periodo = periodo;
        this.detalles = new ArrayList<>();
    }

    public void agregarDetalle(DetalleNomina d) {
        detalles.add(d);
    }

    public String getPeriodo() { return periodo; }
    public List<DetalleNomina> getDetalles() { return detalles; }

    public double getTotalAportesPatronales() {
        double total = 0;
        for (DetalleNomina d : detalles) total += d.getAportePatronalTotal();
        return total;
    }

    public double getTotalNeto() {
        double total = 0;
        for (DetalleNomina d : detalles) total += d.getSalarioNeto();
        return total;
    }
}
