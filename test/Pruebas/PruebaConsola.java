package Pruebas;

import AccesoDatos.archivo.EmpleadoDAO;
import Entidades.DetalleNomina;
import Entidades.Empleado;
import Excepciones.NominaException;
import Logica.CalculoNominaCR;
import java.io.IOException;

/**
 * Clase de prueba en consola, tal como pide la Etapa 2 del enunciado:
 * "demostrables desde una clase de prueba en consola, todavía no necesitan
 * ventanas". También sirve para verificar a mano los 3 casos de cálculo que
 * pide la Etapa 3 (comparar contra Excel/papel).
 *
 * RESUMEN: vive en la carpeta test/ (raíz de pruebas de NetBeans), separada
 * de src/, para que quede claro que no es parte del sistema entregado al
 * usuario final, solo una herramienta de verificación del desarrollador.
 */
public class PruebaConsola {

    public static void main(String[] args) {
        try {
            EmpleadoDAO dao = new EmpleadoDAO();
            CalculoNominaCR calculador = new CalculoNominaCR();

            Empleado e1 = new Empleado("101110111", "Ana", "Rodríguez", "ana@correo.cr", "Analista", 600000);
            e1.setHorasExtra(5);

            dao.crear(e1); // el id se lo asigna AccesoDatos.base.IdControl automáticamente
            System.out.println("Empleado guardado: " + e1);

            DetalleNomina detalle = calculador.calcular(e1, "2026-07");
            System.out.println("--- Resultado del cálculo ---");
            System.out.println("Salario bruto: " + detalle.getSalarioBruto());
            System.out.println("Total deducciones trabajador: " + detalle.getTotalDeduccionesTrabajador());
            System.out.println("Impuesto renta: " + detalle.getImpuestoRenta());
            System.out.println("Salario neto: " + detalle.getSalarioNeto());
            System.out.println("Aporte patronal: " + detalle.getAportePatronalTotal());

            System.out.println("\n--- Lista de empleados en archivo ---");
            java.util.List<Empleado> lista = new java.util.ArrayList<>();
            dao.listar(lista);
            for (Empleado e : lista) {
                System.out.println(e);
            }

        } catch (IOException | NominaException e) {
            System.err.println("Error en la prueba: " + e.getMessage());
        }
    }
}
