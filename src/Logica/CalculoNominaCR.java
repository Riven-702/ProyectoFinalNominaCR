package Logica;

import Entidades.Empleado;
import Entidades.DetalleNomina;
import Excepciones.NominaException;
import Utilidades.Constantes;

/**
 * Calcula la nómina sencilla solicitada.
 *
 * No contempla horas extra, feriados, impuesto sobre la renta ni otros
 * conceptos ajenos al alcance definido para este programa.
 */
public class CalculoNominaCR extends CalculoBase {

    @Override
    public DetalleNomina calcular(Empleado empleado, String periodo) throws NominaException {
        validarEmpleado(empleado);

        double bruto = empleado.getSalarioBase();

        double sem = bruto * Constantes.CCSS_SEM_TRABAJADOR;
        double ivm = bruto * Constantes.CCSS_IVM_TRABAJADOR;
        double banco = bruto * Constantes.BANCO_POPULAR_TRABAJADOR;

        double totalDeducciones = bruto * Constantes.DEDUCCION_TRABAJADOR_TOTAL;
        double neto = bruto - totalDeducciones;

        double aportePatronal = bruto * Constantes.CARGA_PATRONAL_TOTAL;
        double costoPatrono = bruto + aportePatronal;

        DetalleNomina detalle = new DetalleNomina();
        detalle.setCedulaEmpleado(empleado.getCedula());
        detalle.setPeriodo(periodo);
        detalle.setSalarioBase(bruto);
        detalle.setMontoHorasExtra(0);
        detalle.setSalarioBruto(bruto);
        detalle.setDeduccionCcssSem(sem);
        detalle.setDeduccionCcssIvm(ivm);
        detalle.setDeduccionBancoPopular(banco);
        detalle.setTotalDeduccionesTrabajador(totalDeducciones);
        detalle.setImpuestoRenta(0);
        detalle.setAportePatronalTotal(aportePatronal);
        detalle.setSalarioNeto(neto);

        return detalle;
    }

    /**
     * Costo total del empleado para el patrono.
     */
    public double calcularCostoPatronal(double bruto) {
        return bruto + (bruto * Constantes.CARGA_PATRONAL_TOTAL);
    }
}
