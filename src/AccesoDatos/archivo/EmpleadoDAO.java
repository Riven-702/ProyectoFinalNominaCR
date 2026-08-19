package AccesoDatos.archivo;

import AccesoDatos.base.ArchivoDAO;
import Entidades.Empleado;
import Excepciones.ArchivoInvalidoException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import Utilidades.NombresArchivos;

/**
 * DAO concreto para la entidad Empleado. Extiende ArchivoDAO<Empleado>, por
 * lo que "crear" y "cargarPorId" (por el id técnico autonumérico) ya vienen
 * implementados desde la clase base; aquí solo se completan:
 *
 * 1) los 6 métodos abstractos que pide ArchivoDAO (conversión objeto<->línea)
 * 2) "actualizar", "eliminarPorId" y "listar", que la clase base deja
 *    pendientes (siguen el patrón: leer todo a memoria, modificar, reescribir).
 *
 * RESUMEN: formato de línea -> id,cedula,nombre,apellidos,correo,puesto,
 * salarioBase,horasExtra,activo (separador coma, igual que la arquitectura
 * de referencia).
 */
public class EmpleadoDAO extends ArchivoDAO<Empleado> {

    public EmpleadoDAO() throws IOException {
        super(NombresArchivos.EMPLEADOS.getNombreArchivo());
    }

    @Override
    protected int getId(Empleado obj) { return obj.getId(); }

    @Override
    protected void setId(Empleado obj, int id) { obj.setId(id); }

    @Override
    protected String toLinea(Empleado obj) {
        return obj.getId() + "," + obj.getCedula() + "," + obj.getNombre() + "," +
               obj.getApellidos() + "," + obj.getCorreo() + "," + obj.getPuesto() + "," +
               obj.getSalarioBase() + "," + obj.getHorasExtra() + "," + obj.isActivo();
    }

    @Override
    protected void llenarDesdeLinea(Empleado obj, String linea) {
        String[] p = linea.split(",", -1);
        obj.setId(Integer.parseInt(p[0]));
        obj.setCedula(p[1]);
        obj.setNombre(p[2]);
        obj.setApellidos(p[3]);
        obj.setCorreo(p[4]);
        obj.setPuesto(p[5]);
        obj.setSalarioBase(Double.parseDouble(p[6]));
        obj.setHorasExtra(Double.parseDouble(p[7]));
        obj.setActivo(Boolean.parseBoolean(p[8]));
    }

    @Override
    protected void limpiar(Empleado obj) { obj.limpiar(); }

    @Override
    protected Empleado crearVacio() { return new Empleado(); }

    /**
     * Se sobrescribe "crear" para agregar la regla de negocio de unicidad
     * de cédula ANTES de delegar en la implementación genérica de la clase
     * base (super.crear), que es la que realmente asigna el id y escribe
     * la línea en el archivo.
     */
    @Override
    public void crear(Empleado obj) throws IOException {
        if (existeCedula(obj.getCedula())) {
            throw new ArchivoInvalidoException("Ya existe un empleado con la cédula " + obj.getCedula());
        }
        super.crear(obj);
    }

    @Override
    public void actualizar(Empleado obj) throws IOException {
        List<Empleado> lista = new ArrayList<>();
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
            throw new ArchivoInvalidoException("No se puede actualizar: empleado con id " + obj.getId() + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void eliminarPorId(int id) throws IOException {
        List<Empleado> lista = new ArrayList<>();
        listar(lista);
        boolean removido = lista.removeIf(e -> e.getId() == id);
        if (!removido) {
            throw new ArchivoInvalidoException("No se puede eliminar: empleado con id " + id + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void listar(List<Empleado> destino) throws IOException {
        java.io.File archivo = new java.io.File(nombreArchivo);
        if (!archivo.exists()) return;

        try (BufferedReader bR = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = bR.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                try {
                    Empleado e = crearVacio();
                    llenarDesdeLinea(e, linea);
                    destino.add(e);
                } catch (Exception ex) {
                    throw new ArchivoInvalidoException(
                        "Formato inválido en la línea " + numeroLinea + " del archivo de empleados.", ex);
                }
            }
        }
    }

    /** Búsqueda adicional por cédula (identificador de negocio), no forma parte de IRepositorio. */
    public Empleado buscarPorCedula(String cedula) throws IOException {
        List<Empleado> lista = new ArrayList<>();
        listar(lista);
        for (Empleado e : lista) {
            if (e.getCedula().equals(cedula)) return e;
        }
        throw new ArchivoInvalidoException("Empleado no encontrado con cédula: " + cedula);
    }

    private boolean existeCedula(String cedula) throws IOException {
        List<Empleado> lista = new ArrayList<>();
        listar(lista);
        for (Empleado e : lista) {
            if (e.getCedula().equals(cedula)) return true;
        }
        return false;
    }

    /** Reescribe el archivo completo con la lista actualizada. */
    private void reescribirArchivo(List<Empleado> lista) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo, false))) {
            for (Empleado e : lista) {
                bW.write(toLinea(e));
                bW.newLine();
            }
        }
    }
}
