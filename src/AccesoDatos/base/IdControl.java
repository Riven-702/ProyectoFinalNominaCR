package AccesoDatos.base;

import Utilidades.NombresArchivos;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Lleva el control de los IDs autoincrementales de cada archivo de datos,
 * guardándolos en "data/id_control.txt" con líneas "nombreArchivo=ultimoId".
 *
 * RESUMEN: es un Singleton (un solo objeto IdControl en toda la aplicación,
 * getInstance() siempre devuelve la misma instancia) para que dos DAOs
 * distintos (EmpleadoDAO, UsuarioDAO...) nunca generen IDs en paralelo sin
 * coordinarse. Reproduce la clase IdControl de la arquitectura de
 * referencia del curso, CON UNA CORRECCIÓN:
 *
 * CORRECCIÓN APLICADA: en cargarIds(), la condición original de la
 * referencia era
 *     if (linea.isEmpty() || !linea.contains("="))
 * lo cual, al revés de lo que parece, hacía que el código de adentro
 * (split("=") y guardar en el mapa) SOLO se ejecutara para líneas vacías o
 * sin "=", es decir, NUNCA para una línea válida como "empleados=7". Eso
 * provocaba que el mapa de IDs quedara siempre vacío y que
 * getSiguienteId(...) reiniciara en 1 cada vez, generando IDs duplicados.
 * Aquí se corrigió a "if (!linea.isEmpty() && linea.contains("="))".
 */
public class IdControl {

    private static IdControl instancia;
    private final String archivoControl;
    private final Map<String, Integer> idMap;

    // constructor privado (patrón Singleton)
    private IdControl() throws IOException {
        this.archivoControl = NombresArchivos.ID_CONTROL.getNombreArchivo();
        this.idMap = new HashMap<>();
        asegurarArchivo();
        cargarIds();
    }

    private void asegurarArchivo() throws IOException {
        File file = new File(this.archivoControl);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    // acceso único (Singleton)
    public static synchronized IdControl getInstance() throws IOException {
        if (instancia == null) {
            instancia = new IdControl();
        }
        return instancia;
    }

    private void cargarIds() throws IOException {
        idMap.clear();
        try (BufferedReader bR = new BufferedReader(new FileReader(archivoControl))) {
            String linea;
            while ((linea = bR.readLine()) != null) {
                linea = linea.trim();
                // CORRECCIÓN: procesar la línea SOLO cuando NO está vacía Y SÍ
                // contiene "=" (antes la condición estaba invertida).
                if (!linea.isEmpty() && linea.contains("=")) {
                    String[] datos = linea.split("=");
                    if (datos.length != 2) {
                        continue;
                    }
                    idMap.put(datos[0].trim(), Integer.valueOf(datos[1].trim()));
                }
            }
        }
    }

    public synchronized int getSiguienteId(String nombreArchivo) throws IOException {
        cargarIds();
        int siguienteId = idMap.getOrDefault(nombreArchivo, 1);
        idMap.put(nombreArchivo, siguienteId + 1);
        guardarIds();
        return siguienteId;
    }

    private void guardarIds() throws IOException {
        try (BufferedWriter bW = new BufferedWriter(new FileWriter(archivoControl))) {
            for (Map.Entry<String, Integer> entrada : idMap.entrySet()) {
                bW.append(entrada.getKey() + "=" + entrada.getValue());
                bW.newLine();
            }
        }
    }
}
