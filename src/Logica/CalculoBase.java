package Logica;

import Entidades.Empleado;
import Entidades.DetalleNomina;
import Excepciones.NominaException;

/**
 * Clase abstracta base para el cálculo de nómina.
 */
public abstract class CalculoBase {

    protected void validarEmpleado(Empleado empleado) throws NominaException {
        if (empleado == null) {
            throw new NominaException("No se puede calcular la nómina: empleado nulo.");
        }
        if (!empleado.isActivo()) {
            throw new NominaException("No se puede calcular la nómina de un empleado inactivo.");
        }
        if (empleado.getSalarioBase() <= 0) {
            throw new NominaException("El salario bruto debe ser mayor a cero.");
        }
    }

    public abstract DetalleNomina calcular(Empleado empleado, String periodo)
            throws NominaException;
}
