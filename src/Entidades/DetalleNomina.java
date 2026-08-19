package Entidades;

/**
 * Guarda el desglose completo del cálculo de una nómina para UN empleado
 * en UN período. Es pura "bolsa de datos" (sin lógica de cálculo adentro):
 * Logica.CalculoNominaCR la llena, y esta clase solo la almacena/expone.
 *
 * RESUMEN: sigue el mismo patrón id/limpiar()/toString() que Empleado y
 * Usuario para poder persistirse a través de
 * AccesoDatos.archivo.DetalleNominaDAO extends AccesoDatos.base.ArchivoDAO.
 */
public class DetalleNomina {

    private int id;
    private String cedulaEmpleado;
    private String periodo; // ej. "2026-07"
    private double salarioBase;
    private double montoHorasExtra;
    private double salarioBruto;

    // Deducciones al trabajador
    private double deduccionCcssSem;
    private double deduccionCcssIvm;
    private double deduccionBancoPopular;
    private double totalDeduccionesTrabajador;
    private double impuestoRenta;

    // Aportes patronales (no se restan al trabajador, son informativos/del patrono)
    private double aportePatronalTotal;

    private double salarioNeto;

    public DetalleNomina() {
        limpiar();
    }

    public final void limpiar() {
        this.id = 0;
        this.cedulaEmpleado = "";
        this.periodo = "";
        this.salarioBase = 0;
        this.montoHorasExtra = 0;
        this.salarioBruto = 0;
        this.deduccionCcssSem = 0;
        this.deduccionCcssIvm = 0;
        this.deduccionBancoPopular = 0;
        this.totalDeduccionesTrabajador = 0;
        this.impuestoRenta = 0;
        this.aportePatronalTotal = 0;
        this.salarioNeto = 0;
    }

    @Override
    public String toString() {
        return "DetalleNomina{id=" + id + ", cedula=" + cedulaEmpleado + ", periodo=" + periodo
                + ", bruto=" + salarioBruto + ", neto=" + salarioNeto + "}";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCedulaEmpleado() { return cedulaEmpleado; }
    public void setCedulaEmpleado(String v) { this.cedulaEmpleado = v; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String v) { this.periodo = v; }

    public double getSalarioBase() { return salarioBase; }
    public void setSalarioBase(double v) { this.salarioBase = v; }

    public double getMontoHorasExtra() { return montoHorasExtra; }
    public void setMontoHorasExtra(double v) { this.montoHorasExtra = v; }

    public double getSalarioBruto() { return salarioBruto; }
    public void setSalarioBruto(double v) { this.salarioBruto = v; }

    public double getDeduccionCcssSem() { return deduccionCcssSem; }
    public void setDeduccionCcssSem(double v) { this.deduccionCcssSem = v; }

    public double getDeduccionCcssIvm() { return deduccionCcssIvm; }
    public void setDeduccionCcssIvm(double v) { this.deduccionCcssIvm = v; }

    public double getDeduccionBancoPopular() { return deduccionBancoPopular; }
    public void setDeduccionBancoPopular(double v) { this.deduccionBancoPopular = v; }

    public double getTotalDeduccionesTrabajador() { return totalDeduccionesTrabajador; }
    public void setTotalDeduccionesTrabajador(double v) { this.totalDeduccionesTrabajador = v; }

    public double getImpuestoRenta() { return impuestoRenta; }
    public void setImpuestoRenta(double v) { this.impuestoRenta = v; }

    public double getAportePatronalTotal() { return aportePatronalTotal; }
    public void setAportePatronalTotal(double v) { this.aportePatronalTotal = v; }

    public double getSalarioNeto() { return salarioNeto; }
    public void setSalarioNeto(double v) { this.salarioNeto = v; }
}
