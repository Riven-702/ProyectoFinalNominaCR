package AccesoDatos.contratos;

import java.io.IOException;
import java.util.List;

/**
 * Interfaz que estandariza las operaciones CRUD contra un archivo de texto,
 * sin importar qué entidad se esté guardando (Empleado, Usuario, etc.).
 *
 * RESUMEN: idéntica a la interfaz IRepositorio<T> de la arquitectura de
 * referencia del curso (Semana11_Arquitectura). Cada DAO concreto
 * (EmpleadoDAO, UsuarioDAO, DetalleNominaDAO...) la implementa a través de
 * AccesoDatos.base.ArchivoDAO<T>.
 *
 * @param <T> tipo de entidad que maneja el repositorio (Empleado, Usuario, etc.)
 */
public interface IRepositorio<T> {

    void crear(T obj) throws IOException;
    void cargarPorId(T obj) throws IOException;
    void actualizar(T obj) throws IOException;
    void eliminarPorId(int id) throws IOException;
    void listar(List<T> destino) throws IOException;
}
