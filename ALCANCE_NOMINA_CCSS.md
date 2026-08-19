# Sistema sencillo de Nómina CCSS

Este proyecto conserva la arquitectura del ProyectoFinalNomina de referencia:
`Presentacion`, `Logica`, `Entidades`, `AccesoDatos`, `Excepciones`, `Utilidades`
y `Reportes`.

## Alcance

El cálculo utilizado es:

- Salario bruto mensual.
- CCSS SEM trabajador: 5,50%.
- CCSS IVM trabajador: 4,33%.
- Banco Popular trabajador: 1,00%.
- Total deducciones trabajador: 10,83%.
- Salario neto = salario bruto - 10,83%.
- Cargas patronales: 26,83%.
- Costo total patronal = salario bruto + 26,83%.

Se omiten deliberadamente:

- horas extra;
- feriados;
- impuesto sobre la renta;
- cualquier cálculo adicional no solicitado.

## Ejemplo de referencia

Con salario bruto de ₡725.000,00:

- SEM: ₡39.875,00
- IVM: ₡31.392,50
- Banco Popular: ₡7.250,00
- Total deducciones: ₡78.517,50
- Salario neto: ₡646.482,50
- Cargas patronales 26,83%: ₡194.517,50
- Costo total para el patrono: ₡919.517,50

Nota: el costo patronal anterior es el resultado matemático de 725.000 × 26,83%.
El valor ₡919.667,50 indicado en el planteamiento no coincide con esa multiplicación.

## Interfaz

Se conserva el estilo Swing del proyecto de referencia:

1. Login.
2. Menú principal.
3. Gestión de empleados.
4. Nómina CCSS.

La ventana de nómina permite:

- seleccionar empleado;
- indicar período;
- calcular;
- generar reporte PDF del trabajador;
- generar reporte PDF patronal.

## Reportes

El reporte del trabajador contiene únicamente el salario bruto, las tres deducciones
que forman el 10,83%, el total de deducciones y el salario neto.

El reporte patronal contiene salario bruto, cargas patronales del 26,83% y costo total
para el patrono.

La generación de PDF conserva el uso de iText del ProyectoFinalNomina original.
