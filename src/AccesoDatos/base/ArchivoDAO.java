package AccesoDatos.base;

import AccesoDatos.contratos.IRepositorio;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Clase abstracta genérica que implementa el acceso a archivo de texto
 * plano para cualquier entidad T, dejando a cada subclase (EmpleadoDAO,
 * UsuarioDAO, DetalleNominaDAO) decidir CÓMO se convierte esa entidad a/desde
 * una línea de texto.
 *
 * RESUMEN: reproduce exactamente AccesoDatos.base.ArchivoDAO<T> de la
 * arquitectura de referencia del curso (Semana11_Arquitectura). Implementa
 * ya "crear" y "cargarPorId" de forma genérica usando los métodos
 * abstractos de abajo; "actualizar", "eliminarPorId" y "listar" (los otros
 * tres de IRepositorio<T>) quedan abstractos/pendientes: cada subclase
 * concreta los implementa siguiendo el mismo patrón de lectura/reescritura
 * completa del archivo (los archivos de texto plano no permiten editar una
 * sola línea intermedia sin reescribir el resto).
 *
 * Único cambio respecto a la referencia: se removió el import no usado
 * "javax.swing.text.BoxView" y se agregó mkdirs() defensivo por si la
 * carpeta "data/" todavía no existe.
 *
 * @param <T> tipo de entidad concreta (Empleado, Usuario, DetalleNomina...)
 */
public abstract class ArchivoDAO<T> implements IRepositorio<T> {

    protected final String nombreArchivo;
    protected final IdControl idControl;

    public ArchivoDAO(String nombreArchivo) throws IOException {
        this.nombreArchivo = nombreArchivo;
        this.idControl = IdControl.getInstance();
        asegurarArchivo();
    }

    private void asegurarArchivo() throws IOException {
        File archivo = new File(nombreArchivo);
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }
        if (!archivo.exists()) archivo.createNewFile();
    }

    // se implementan en los DAO de las entidades concretas, por herencia
    protected abstract int getId(T obj);
    protected abstract void setId(T obj, int id);
    protected abstract String toLinea(T obj);
    protected abstract void llenarDesdeLinea(T obj, String linea);
    protected abstract void limpiar(T obj);
    protected abstract T crearVacio();

    @Override
    public void crear(T obj) throws IOException {

        if (getId(obj) == 0) {
            int id = idControl.getSiguienteId(nombreArchivo);
            setId(obj, id);
        }

        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo, true))) {
            bW.append(toLinea(obj));
            bW.newLine();
        }
    }

    @Override
    public void cargarPorId(T obj) throws IOException {
        int idObjeto = getId(obj);
        if (idObjeto <= 0) {
            limpiar(obj);
            setId(obj, 0);
            return;
        }

        try (BufferedReader bR = new BufferedReader(new FileReader(nombreArchivo))) {

            String linea;

            while ((linea = bR.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                String[] datos = linea.split(",");
                int idLinea = Integer.parseInt(datos[0]);
                if (idLinea == idObjeto) {
                    llenarDesdeLinea(obj, linea);
                    return;
                }
            }
        }
        limpiar(obj);
        setId(obj, 0);
    }
}
