package AccesoDatos.archivo;

import AccesoDatos.base.ArchivoDAO;
import Entidades.Usuario;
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
 * DAO concreto para la entidad Usuario (login). Mismo patrón que
 * EmpleadoDAO: extiende ArchivoDAO<Usuario> y completa los métodos que la
 * base deja pendientes.
 *
 * RESUMEN: formato de línea -> id,cedula,nombre,apellidos,correo,username,
 * password,rol (separador coma).
 */
public class UsuarioDAO extends ArchivoDAO<Usuario> {

    public UsuarioDAO() throws IOException {
        super(NombresArchivos.USUARIOS.getNombreArchivo());
        crearUsuarioAdminSiNoExiste();
    }

    /** Si el archivo está recién creado (vacío), se agrega un usuario admin de prueba. */
    private void crearUsuarioAdminSiNoExiste() throws IOException {
        List<Usuario> lista = new ArrayList<>();
        listar(lista);
        if (lista.isEmpty()) {
            Usuario admin = new Usuario("000000000", "Admin", "Sistema",
                    "admin@empresa.cr", "admin", "admin123", "ADMIN");
            crear(admin);
        }
    }

    @Override
    protected int getId(Usuario obj) { return obj.getId(); }

    @Override
    protected void setId(Usuario obj, int id) { obj.setId(id); }

    @Override
    protected String toLinea(Usuario obj) {
        return obj.getId() + "," + obj.getCedula() + "," + obj.getNombre() + "," +
               obj.getApellidos() + "," + obj.getCorreo() + "," + obj.getUsername() + "," +
               obj.getPassword() + "," + obj.getRol();
    }

    @Override
    protected void llenarDesdeLinea(Usuario obj, String linea) {
        String[] p = linea.split(",", -1);
        obj.setId(Integer.parseInt(p[0]));
        obj.setCedula(p[1]);
        obj.setNombre(p[2]);
        obj.setApellidos(p[3]);
        obj.setCorreo(p[4]);
        obj.setUsername(p[5]);
        obj.setPassword(p[6]);
        obj.setRol(p[7]);
    }

    @Override
    protected void limpiar(Usuario obj) { obj.limpiar(); }

    @Override
    protected Usuario crearVacio() { return new Usuario(); }

    @Override
    public void actualizar(Usuario obj) throws IOException {
        List<Usuario> lista = new ArrayList<>();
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
            throw new ArchivoInvalidoException("No se puede actualizar: usuario con id " + obj.getId() + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void eliminarPorId(int id) throws IOException {
        List<Usuario> lista = new ArrayList<>();
        listar(lista);
        boolean removido = lista.removeIf(u -> u.getId() == id);
        if (!removido) {
            throw new ArchivoInvalidoException("No se puede eliminar: usuario con id " + id + " no existe.");
        }
        reescribirArchivo(lista);
    }

    @Override
    public void listar(List<Usuario> destino) throws IOException {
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
                    Usuario u = crearVacio();
                    llenarDesdeLinea(u, linea);
                    destino.add(u);
                } catch (Exception ex) {
                    throw new ArchivoInvalidoException(
                        "Formato inválido en la línea " + numeroLinea + " del archivo de usuarios.", ex);
                }
            }
        }
    }

    /** Búsqueda adicional por username (necesaria para el login), no forma parte de IRepositorio. */
    public Usuario buscarPorUsername(String username) throws IOException {
        List<Usuario> lista = new ArrayList<>();
        listar(lista);
        for (Usuario u : lista) {
            if (u.getUsername().equals(username)) return u;
        }
        throw new ArchivoInvalidoException("Usuario no encontrado: " + username);
    }

    private void reescribirArchivo(List<Usuario> lista) throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(nombreArchivo, false))) {
            for (Usuario u : lista) {
                bW.write(toLinea(u));
                bW.newLine();
            }
        }
    }
}
