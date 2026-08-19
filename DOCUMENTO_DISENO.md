# Documento de Diseño — Sistema de Cálculo de Nómina (Costa Rica)

> **Versión actualizada**: esta versión adopta la arquitectura por capas
> vista en clase (paquetes PascalCase, `IRepositorio<T>` + `ArchivoDAO<T>`
> genérico + `IdControl` singleton para IDs autoincrementales), tal como el
> archivo de referencia `Semana11_Arquitectura`.

## 1. Estructura de paquetes

```
src
 ├── Entidades       (Persona [abstracta], Empleado, Usuario, DetalleNomina, Nomina)
 ├── Excepciones     (ArchivoInvalidoException, AutenticacionFallidaException,
 │                    DatosInvalidosException, NominaException,
 │                    ReporteException, CorreoException)
 ├── AccesoDatos
 │    ├── contratos  (IRepositorio<T>)
 │    ├── base       (ArchivoDAO<T> [abstracta], IdControl [singleton])
 │    ├── archivo    (EmpleadoDAO, UsuarioDAO, DetalleNominaDAO)
 │    └── memoria    (reservado para una futura implementación en memoria)
 ├── Logica
 │    ├── contratos  (IGeneradorReporte)
 │    ├── CalculoBase [abstracta], CalculoNominaCR, AutenticacionService
 ├── Reportes        (GeneradorReportePDF -> implementa IGeneradorReporte con iText)
 ├── Correo          (EnviadorCorreo -> JavaMail)
 ├── Presentacion    (LoginFrame, MenuPrincipalFrame, GestionEmpleadosFrame,
 │                    NominaFrame, Main)
 └── Utilidades      (NombresArchivos [enum], Constantes, ValidadorUtil)

test
 └── Pruebas         (PruebaConsola)
```

## 2. Diagrama de clases (descripción textual)

- `Entidades.Persona` (abstracta) — superclase de `Empleado` y `Usuario`.
  Guarda `id` (identificador técnico autonumérico) y los datos comunes
  (cedula, nombre, apellidos, correo); declara `limpiar()` y `descripcion()`
  como métodos abstractos. **Relación: herencia.**
- `Entidades.Empleado extends Persona` / `Entidades.Usuario extends Persona`
  — agregan sus atributos propios y su propio `toString()`.
- `Entidades.Nomina` **tiene** una lista de `Entidades.DetalleNomina`
  (**composición**), armada en memoria para el resumen del patrono.
- `AccesoDatos.contratos.IRepositorio<T>` (interfaz) — la **implementa**
  (indirectamente, a través de `ArchivoDAO<T>`) cada DAO concreto.
- `AccesoDatos.base.ArchivoDAO<T>` (abstracta) — implementa `crear` y
  `cargarPorId` de forma genérica; deja `actualizar`, `eliminarPorId` y
  `listar` para que cada subclase los complete. La **extienden**
  `AccesoDatos.archivo.EmpleadoDAO`, `UsuarioDAO` y `DetalleNominaDAO`.
- `AccesoDatos.base.IdControl` — Singleton que asigna IDs autoincrementales
  por archivo, usado por `ArchivoDAO<T>.crear(...)`.
- `Logica.CalculoBase` (abstracta) — la **extiende** `Logica.CalculoNominaCR`.
- `Logica.contratos.IGeneradorReporte` (interfaz) — la **implementa**
  `Reportes.GeneradorReportePDF`.
- `Logica.AutenticacionService` — usa (asociación) `UsuarioDAO` para el login.
- `Presentacion.*Frame` — usan (asociación) las clases de `Logica`,
  `AccesoDatos`, `Reportes` y `Correo`, pero **nunca calculan** por sí mismas.

## 3. Formato de los archivos de texto

Separador usado: `,` (coma), siguiendo la arquitectura de referencia
(`ArchivoDAO.cargarPorId` hace `linea.split(",")`). Una línea = un registro,
identificado por un **id entero autonumérico** (primera columna).

| Archivo                    | Formato de cada línea                                                                                     |
|-----------------------------|-------------------------------------------------------------------------------------------------------------|
| `data/empleados.txt`        | `id,cedula,nombre,apellidos,correo,puesto,salarioBase,horasExtra,activo`                                     |
| `data/usuarios.txt`         | `id,cedula,nombre,apellidos,correo,username,password,rol`                                                    |
| `data/detalles_nomina.txt`  | `id,cedulaEmpleado,periodo,salarioBruto,totalDeduccionesTrabajador,impuestoRenta,aportePatronalTotal,salarioNeto` |
| `data/id_control.txt`       | `nombreArchivo=ultimoIdAsignado` (una línea por archivo controlado)                                          |

**Garantía de integridad al leer/escribir:**
- `IdControl` asigna un id nuevo únicamente cuando `getId(obj) == 0`, evitando
  colisiones entre DAOs distintos.
- `EmpleadoDAO.crear(...)` valida que la cédula no esté duplicada ANTES de
  llamar a `super.crear(...)` (regla de negocio, no de `ArchivoDAO`).
- Al leer (`listar`), cada línea se parsea dentro de un `try/catch`; si el
  formato es inválido se lanza `ArchivoInvalidoException` con el número de
  línea afectado.
- `actualizar`/`eliminarPorId` usan el patrón "leer todo a memoria →
  modificar la lista → reescribir el archivo completo".

## 4. Excepciones personalizadas previstas

| Excepción                        | Cuándo se lanza                                                        |
|-----------------------------------|-------------------------------------------------------------------------|
| `Excepciones.ArchivoInvalidoException` (**extiende `IOException`**) | Archivo inexistente, ilegible, línea corrupta, o regla de integridad violada (ej. cédula duplicada). |
| `Excepciones.AutenticacionFallidaException` | Usuario no existe, contraseña incorrecta o usuario bloqueado.           |
| `Excepciones.DatosInvalidosException`       | Campos vacíos, formato numérico o de correo inválido en un formulario.  |
| `Excepciones.NominaException`               | Reglas de negocio del cálculo violadas (salario ≤ 0, empleado inactivo).|
| `Excepciones.ReporteException`              | Error al generar el PDF con iText.                                       |
| `Excepciones.CorreoException`                | Fallo de JavaMail (sin conexión, credenciales inválidas, correo inexistente). |

**Nota de diseño importante:** `ArchivoInvalidoException` extiende
`IOException` (no `Exception` directo). Esto es obligatorio porque
`AccesoDatos.contratos.IRepositorio<T>` declara sus métodos con
`throws IOException`; en Java, una implementación solo puede lanzar ese
tipo o una subclase de él. Al heredar de `IOException`, la excepción sigue
siendo 100% compatible con la interfaz, pero conserva su nombre y mensaje
propios.

## 5. Corrección aplicada al material de referencia

En `AccesoDatos.base.IdControl.cargarIds()`, la condición original
`if (linea.isEmpty() || !linea.contains("="))` estaba invertida: con esa
condición, el bloque que interpreta `"archivo=id"` **nunca** se ejecutaba
para una línea válida, por lo que el mapa de IDs quedaba siempre vacío y
`getSiguienteId(...)` reiniciaba en 1 en cada llamada, generando IDs
duplicados. Se corrigió a
`if (!linea.isEmpty() && linea.contains("="))`. Verificado con pruebas
(`test/Pruebas/PruebaConsola.java`): al crear un segundo empleado, recibió
`id = 2` (no se reinició a 1).

## 6. Decisiones de diseño justificadas

- **`CalculoBase` es clase abstracta, no interfaz**, porque comparte código
  ya implementado (`validarEmpleado`) entre todas las normativas de cálculo
  posibles.
- **`IRepositorio<T>` e `IGeneradorReporte` son interfaces**, porque
  estandarizan un *contrato* que distintas clases concretas pueden
  implementar de formas totalmente distintas por dentro (archivo de texto
  vs. memoria; iText vs. otra librería).
- Se mantiene **`id` (técnico) y `cedula` (de negocio)** como campos
  separados en `Empleado`/`Usuario`: el `id` es el que usa `ArchivoDAO<T>`
  para `cargarPorId`/`actualizar`/`eliminarPorId` (patrón de la
  arquitectura de referencia), mientras que `cedula` es el identificador
  real de la persona, usado en las pantallas y en las reglas de negocio
  (unicidad, búsqueda).
- La capa **`Presentacion` nunca calcula**: todos los `JFrame` delegan en
  `Logica`, `AccesoDatos`, `Reportes` y `Correo`.
