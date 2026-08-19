package Logica.contratos;

import Entidades.DetalleNomina;
import Entidades.Empleado;
import Entidades.Nomina;
import Excepciones.ReporteException;

/**
 * Contrato para generar los reportes PDF del sistema.
 */
public interface IGeneradorReporte {

    String generarColillaEmpleado(
            Empleado empleado,
            DetalleNomina detalle,
            String rutaDestino) throws ReporteException;

    String generarResumenPatrono(
            Nomina nomina,
            String rutaDestino) throws ReporteException;
}
