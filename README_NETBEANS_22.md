# Configuración para NetBeans 22

Esta versión corrige las propiedades Ant requeridas por el `build-impl.xml` de NetBeans.

Propiedades importantes:
- `dist.dir=dist`
- `dist.jar=${dist.dir}/ProyectoNominaCCSS_Sencillo.jar`
- `dist.javadoc.dir=${dist.dir}/javadoc`
- `build.dir=build`
- `build.classes.dir=${build.dir}/classes`
- `build.generated.dir=${build.dir}/generated`

El error `Must set dist.javadoc.dir` no corresponde a JavaMail ni a iText.
Es una propiedad de construcción/documentación de Ant que el script de NetBeans necesita.

Después de abrir el proyecto:
1. Ejecutar Clean and Build.
2. Ejecutar Run.
3. Si aparece un error de compilación Java, enviar el nuevo mensaje completo.
