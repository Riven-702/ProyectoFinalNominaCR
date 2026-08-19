package AccesoDatos.archivo;

import AccesoDatos.base.ArchivoDAO;
import Entidades.DetalleNomina;
import Excepciones.ArchivoInvalidoException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import Utilidades.NombresArchivos;

/**
 * DAO concreto para el historial de DetalleNomina ya calculados, uno por
 * cada combinación empleado+período. Mismo patrón ArchivoDAO<T> que
 * EmpleadoDAO y UsuarioDAO.
 *
 * RESUMEN: formato de línea -> id,cedulaEmpleado,periodo,salarioBruto,
 * totalDeduccionesTrabajador,impuestoRenta,aportePatronalTotal,salarioNeto
 */
public class DetalleNominaDAO extends ArchivoDAO<DetalleNomina> {

    public DetalleNominaDAO() throws IOException {
        super(NombresArchivos.DETALLES_NOMINA.getNombreArchivo());
    }

    @Override
    protected int getId(DetalleNomina obj) { return obj.getId(); }

    @Override
    protected void setId(DetalleNomina obj, int id) { obj.setId(id); }

    @Override
    protected String toLinea(DetalleNomina obj) {
        return obj.getId() + "," + obj.getCedulaEmpleado() + "," + obj.getPeriodo() + "," +
               obj.getSalarioBruto() + "," + obj.getTotalDeduccionesTrabajador() + "," +
               obj.getImpuestoRenta() + "," + obj.getAportePatronalTotal() + "," + obj.getSalarioNeto();
    }

    @Override
    protected void llenarDesdeLinea(DetalleNomina obj, String linea) {
        String[] p = linea.split(",", -1);
        obj.setId(Integer.parseInt(p[0]));
        obj.setCedulaEmpleado(p[1]);
        obj.setPeriodo(p[2]);
        obj.setSalarioBruto(Double.parseDouble(p[3]));
        obj.setTotalDeduccionesTrabajador(Double.parseDouble(p[4]));
        obj.setImpuestoRenta(Double.parseDouble(p[5]));
        obj.setAportePatronalTotal(Double.parseDouble(p[6]));
        obj.setSalarioNeto(Double.parseDouble(p[7]));
    }

    @Override
    protected void limpiar(DetalleNomina obj) { obj.limpiar(); }

    @Override
    protected DetalleNomina crearVacio() { return new DetalleNomina(); }

    @Override
    public void actualizar(DetalleNomina obj) throws IOException {
        List<DetalleNomina> lista = new ArrayList<>();
        listar(lista);
        boolean encontrado = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == obj.getId()) {
                lista.set(i, obj);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) {
            throw new ArchivoInvalidoException("No se puede actualizar: detalle con id " + obj.getId() + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void eliminarPorId(int id) throws IOException {
        List<DetalleNomina> lista = new ArrayList<>();
        listar(lista);
        boolean removido = lista.removeIf(d -> d.getId() == id);
        if (!removido) {
            throw new ArchivoInvalidoException("No se puede eliminar: detalle con id " + id + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void listar(List<DetalleNomina> destino) throws IOException {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) return;

        try (BufferedReader bR = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = bR.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                try {
                    DetalleNomina d = crearVacio();
                    llenarDesdeLinea(d, linea);
                    destino.add(d);
                } catch (Exception ex) {
                    throw new ArchivoInvalidoException(
                        "Formato inválido en la línea " + numeroLinea + " del archivo de nóminas.", ex);
                }
            }
        }
    }

    /** Devuelve todos los detalles de un período (para armar Entidades.Nomina y el resumen del patrono). */
    public List<DetalleNomina> listarPorPeriodo(String periodo) throws IOException {
        List<DetalleNomina> todos = new ArrayList<>();
        listar(todos);
        List<DetalleNomina> filtrados = new ArrayList<>();
        for (DetalleNomina d : todos) {
            if (d.getPeriodo().equals(periodo)) filtrados.add(d);
        }
        return filtrados;
    }

    private void reescribirArchivo(List<DetalleNomina> lista) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo, false))) {
            for (DetalleNomina d : lista) {
                bW.write(toLinea(d));
                bW.newLine();
            }
        }
    }
}
