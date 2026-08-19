# Guía técnica — Sistema de Cálculo de Nómina (Costa Rica)

## 1. Requisitos

- Java JDK 17 o superior (probado con JDK 21).
- NetBeans IDE 22.
- Librería **iText 5.x** (`itextpdf-5.5.13.jar` o similar).
- Librería **JavaMail**: `javax.mail.jar` (1.6.x) o `jakarta.mail` (que
  conserva el paquete `javax.mail`).

## 2. Cómo abrir el proyecto en NetBeans

1. Abrir NetBeans → File → Open Project → seleccionar la carpeta `NominaCR`.
   Ya trae `nbproject/project.xml`, `project.properties` y `build.xml`, así
   que NetBeans debe reconocerla directamente como proyecto Java (tipo
   `j2seproject`), igual que `Semana11_Arquitectura`.
2. Clic derecho sobre el proyecto → **Properties → Libraries → Add JAR/Folder**
   y agregar (o colocarlas directamente en la carpeta `lib/` del proyecto,
   que ya está referenciada en `project.properties`):
   - `itextpdf-5.5.13.jar` (Maven Central: `com.itextpdf:itextpdf:5.5.13.3`)
   - `javax.mail-1.6.2.jar` (o `jakarta.mail-1.6.7.jar`)
3. Clase principal: **`Presentacion.Main`**.

## 3. Estructura por capas

```
Entidades · Excepciones · Utilidades
AccesoDatos.contratos (IRepositorio<T>)
AccesoDatos.base      (ArchivoDAO<T>, IdControl)
AccesoDatos.archivo   (EmpleadoDAO, UsuarioDAO, DetalleNominaDAO)
Logica.contratos (IGeneradorReporte) · Logica (CalculoBase, CalculoNominaCR, AutenticacionService)
Reportes (GeneradorReportePDF con iText)
Correo   (EnviadorCorreo con JavaMail)
Presentacion (LoginFrame, MenuPrincipalFrame, GestionEmpleadosFrame, NominaFrame, Main)
```

Ver `DOCUMENTO_DISENO.md` para el detalle de cada relación de herencia,
composición e implementación de interfaces, y para la corrección del bug de
`IdControl` que se aplicó sobre el material de referencia.

## 4. Configuración de la cuenta de correo

En `Presentacion.NominaFrame.alEnviarCorreo()` se instancia `Correo.EnviadorCorreo`
con las credenciales de la cuenta remitente. **No dejar la contraseña en el
código en la entrega final**: léanla desde un archivo de configuración
(`config.properties`) fuera del control de versiones, o desde una variable
de entorno. Si usan Gmail, deben generar una **"contraseña de aplicación"**
(no la contraseña normal de la cuenta), con verificación en dos pasos activada.

## 5. Ubicación de los archivos de datos

Se crean automáticamente en la carpeta `data/` (definidos en
`Utilidades.NombresArchivos`):
- `data/id_control.txt` — control de IDs autoincrementales (`AccesoDatos.base.IdControl`)
- `data/empleados.txt`
- `data/usuarios.txt` (se crea con un usuario de prueba: `admin` / `admin123`)
- `data/detalles_nomina.txt`

## 6. Cómo ejecutar

- **Con ventanas:** ejecutar `Presentacion.Main` (Run File en NetBeans, o
  "Run Project" ya que es la clase principal configurada).
- **Solo consola (Etapa 2/3, sin interfaz):** ejecutar `Pruebas.PruebaConsola`
  (está en la carpeta `test/`, no en `src/`, para dejar claro que es una
  herramienta de verificación del desarrollador, no parte del sistema final).

## 7. Estado de este entregable

Este código es una **base funcional completa** de las 7 etapas del
proyecto, reestructurada para seguir el patrón `IRepositorio<T>` +
`ArchivoDAO<T>` + `IdControl` visto en clase. Ya compilé y probé (fuera de
este chat) todas las capas que no dependen de librerías externas
(`Entidades`, `Excepciones`, `Utilidades`, `AccesoDatos`, `Logica` — ver
`test/Pruebas/PruebaConsola.java`), incluyendo la corrección del bug de
`IdControl` (verificado creando dos empleados: recibieron `id=1` e `id=2`
correctamente, sin reiniciarse).

Antes de entregar, el grupo debe:

1. Verificar y **actualizar los porcentajes de CCSS y los tramos de renta**
   contra la normativa vigente, citando la fuente (`Utilidades.Constantes`
   y `Logica.CalculoNominaCR.calcularImpuestoRenta`).
2. Agregar los `.jar` de iText y JavaMail y probar la generación de PDF y
   el envío real de correo (`Reportes`, `Correo`).
3. Completar la **Etapa 6** (matriz de pruebas) y la **Etapa 7**
   (Javadoc final, manual de usuario con capturas, bitácora de IA).
4. **Entender cada línea**: la defensa oral es individual y el profesor
   puede preguntar sobre cualquier fragmento, incluyendo por qué
   `ArchivoInvalidoException` extiende `IOException` y cómo funciona
   `IdControl` como Singleton.


## Adaptación CCSS sencilla

Este archivo fue adaptado para el alcance definido en ALCANCE_NOMINA_CCSS.md.
