// alta  de talleres, incremento/decremento deplazas, precio por plaza >= 0, listado de talleres
// no eliminar un taller si existe dentro de él una plaza confirmada.

// hay que hacer uso de excepciones para verificar
// que las lineas no se han quedado en blanco

// se alamcena en un array
// repositorios: taller, estudiante, matricula. crear una interfaz guardar, listar, buscar, eliminar (se usa para proteger los datos)

// una vez confirmada la matricula no se puede modificar.

hacer un repositorio para cada de una de ellas con una interfaz unica y comun con: añadir, borrar, buscar

hacer una interfaz comun.
servicio comun para todos los repositorios.

MAP: se busca por un clave valor, es decir con el dni se encuentra a un estudiante.
Array list: hay que recorrerlo con condicion para encontrar el estudiante.
en el array list se prioriza el orden.
en el hashmap se prioriza el acceso mediante una clave sin importar el orden


3.1. Talleres YA HAY ALGUNAS COSAS HECHAS HAY QUE SEGUIR REVISANDOLO BIEN
1) Alta de taller: crear taller con id único, nombre, área, precioPlaza ≥ 0 y plazasLibres ≥ 0.
2) Ajuste de plazas: incrementar/decrementar las plazas libres (nunca se deberá permitir que queden
negativas).
3) Actualización de precio: cambiar el precio por plaza (≥ 0) sin afectar a las líneas ya creadas.
4) Consulta: devolver los talleres cuyo nombre contiene un texto dado, sin importar
mayúsculas/minúsculas.
5) Listado: devolver todos los talleres almacenados como una copia inmutable para no exponer
colecciones internas.
6) Eliminación restringida: rechazar eliminar un taller si aparece en una matrícula confirmada.




3.2. Estudiantes
7) Alta de estudiante: crear estudiante con id único, nombre y teléfono.
8) Consulta: devolver los estudiantes cuyo nombre contiene un texto dado, sin importar
mayúsculas/minúsculas.
9) Listado: devolver todos los estudiantes almacenados como una copia inmutable para no exponer
colecciones internas.



3.3. Matrículas
10) Crear matrícula: seleccionar estudiante y un descuento parametrizable (p. ej., 0.10).
11) Añadir líneas: añadir (taller, plazas ≥ 1); la línea captura el precio por plaza aplicado.
12) Confirmar matrícula: validar que, para cada taller, Σ(plazas en la matrícula) ≤ plazas libres actuales;
si es válido, descontar las plazas y marcar como confirmada.
13) Consultas: detalle de matrícula (estudiante, líneas, total sin descuento y con descuento), matrículas
de un estudiante y total recaudado (suma de los totales con descuento de las matrículas
confirmadas).

4. Reglas y validaciones
• Tipos y cálculos: precioPlaza y totales en float (muestra con 2 decimales en la smoke class);
descuento en [0..1] (ejemplo: 10 % como 0,10).
Nota sobre la API de Java: Float.isNaN(valor) comprueba si un float no representa un número
válido (NaN), y Float.isInfinite(valor) comprueba si es infinito positivo o negativo. Ambos métodos
estáticos devuelven boolean y permiten rechazar precios no finitos.
• Plazas: las plazas libres nunca son negativas; para confirmar, por taller t: Σ(plazas(t) en la matrícula)
≤ plazasLibres(t).
• Líneas: plazas ≥ 1.
• Matrícula confirmada ⇒ inmutable (no modificar líneas ni descuento); no se confirma una
matrícula sin líneas.
• Simplicidad: sin bajas, listas de espera, cobros ni fechas.