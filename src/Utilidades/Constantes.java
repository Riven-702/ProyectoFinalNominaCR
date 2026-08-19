package Utilidades;

/**
 * Constantes utilizadas por el cálculo sencillo de nómina de la CCSS.
 *
 * El sistema se limita a:
 * - salario bruto mensual;
 * - deducción del trabajador de 10,83%;
 * - carga patronal de 26,83%;
 * - salario neto y costo total para el patrono.
 */
public final class Constantes {

    public static final double CCSS_SEM_TRABAJADOR = 0.0550;
    public static final double CCSS_IVM_TRABAJADOR = 0.0433;
    public static final double BANCO_POPULAR_TRABAJADOR = 0.0100;

    public static final double DEDUCCION_TRABAJADOR_TOTAL = 0.1083;
    public static final double CARGA_PATRONAL_TOTAL = 0.2683;

    public static final double SALARIO_MAXIMO = 918000.00;
    public static final double SALARIO_EJEMPLO = 725000.00;

    private Constantes() {
    }
}
