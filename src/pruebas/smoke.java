

// aqui se hacen las prubeas de ejecución con un main.
// codigo con situaciones que dice si da el ok o da error

package pruebas;

import dominio.Estudiante;
import dominio.Matricula;
import dominio.Taller;
import servicio.GestionTalleresServicio;
import dominio.areaTaller;

public class smoke {

    private static int fallos = 0;

    // ---------- Utilidades de comprobación ----------

    private static void comprobar(String descripcion, boolean condicion) {
        if (condicion) {
            System.out.println("OK     " + descripcion);
        } else {
            System.out.println("FALLO  " + descripcion);
            fallos++;
        }
    }

    private static boolean casiIgual(float a, float b) {
        return Math.abs(a - b) < 0.001f;
    }

    private static int plazasLibres(GestionTalleresServicio servicio, String textoNombre) {
        return servicio.buscarTalleresPorNombre(textoNombre).get(0).getPlazasLibres();
    }

    private static void esperarError(String descripcion, Class<? extends Exception> tipo, Runnable accion) {
        try {
            accion.run();
            System.out.println("FALLO  " + descripcion + " (no lanzó excepción)");
            fallos++;
        } catch (Exception e) {
            if (tipo.isInstance(e)) {
                System.out.println("OK     " + descripcion + " -> " + e.getMessage());
            } else {
                System.out.println("FALLO  " + descripcion + " (lanzó " + e.getClass().getSimpleName()
                        + ": " + e.getMessage() + ")");
                fallos++;
            }
        }
    }

    // ---------- Guion principal ----------

    public static void main(String[] args) {
        final GestionTalleresServicio servicio = new GestionTalleresServicio();

        // 1. Altas válidas
        servicio.altaTaller("T1", "Yoga", "Salud", 20f, 10);
        servicio.altaTaller("T2", "Pintura", "Arte", 30f, 5);
        servicio.altaTaller("T3", "Cocina", "Gastronomia", 15f, 2);
        servicio.altaEstudiante("E1", "Ana", "600111222");
        servicio.altaEstudiante("E2", "Luis", "600333444");
        comprobar("hay 3 talleres", servicio.listarTalleres().size() == 3);
        comprobar("hay 2 estudiantes", servicio.listarEstudiantes().size() == 2);

        // 2. Errores en altas
        esperarError("taller con id duplicado", IllegalArgumentException.class,
                () -> servicio.altaTaller("T1", "Otro", "Arte", 10f, 1));
        esperarError("taller con precio negativo", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", "Arte", -1f, 1));
        esperarError("taller con precio NaN", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", "Arte", Float.NaN, 1));
        esperarError("taller con plazas negativas", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", "Arte", 10f, -1));
        esperarError("taller con nombre vacío", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "   ", "Arte", 10f, 1));
        esperarError("estudiante con id duplicado", IllegalArgumentException.class,
                () -> servicio.altaEstudiante("E1", "Otra", "1"));

        // 3. Consultas y listados
        comprobar("búsqueda de taller sin distinguir mayúsculas",
                servicio.buscarTalleresPorNombre("YOG").size() == 1);
        comprobar("búsqueda de estudiante sin distinguir mayúsculas",
                servicio.buscarEstudiantesPorNombre("AN").size() == 1);
        esperarError("el listado de talleres no se puede modificar", UnsupportedOperationException.class,
                () -> servicio.listarTalleres().clear());

        // 4. Ajuste de plazas
        servicio.ajustarPlazas("T2", 2);
        servicio.ajustarPlazas("T2", -2);
        comprobar("T2 vuelve a tener 5 plazas", plazasLibres(servicio, "Pintura") == 5);
        esperarError("ajuste que deja plazas negativas", IllegalArgumentException.class,
                () -> servicio.ajustarPlazas("T2", -100));

        // 5. Matrícula 1: descuento 10 %, precio capturado
        Matricula m1 = servicio.crearMatricula("E1", 0.10f);
        servicio.anadirLinea(m1, "T1", 2);    // 2 x 20 = 40
        servicio.anadirLinea(m1, "T2", 1);    // 1 x 30 = 30
        servicio.actualizarPrecio("T1", 25f); // no debe afectar a la línea ya creada
        comprobar("bruto de m1 = 70 (precio capturado)", casiIgual(m1.getImporteBruto(), 70f));
        comprobar("con descuento de m1 = 63", casiIgual(m1.getImporteConDescuento(), 63f));
        comprobar("añadir línea no descuenta plazas", plazasLibres(servicio, "Yoga") == 10);

        servicio.confirmarMatricula(m1);
        comprobar("m1 confirmada", m1.isConfirmada());
        comprobar("T1 tiene 8 plazas", plazasLibres(servicio, "Yoga") == 8);
        comprobar("T2 tiene 4 plazas", plazasLibres(servicio, "Pintura") == 4);

        // 6. Matrícula 2: confirmar es atómico (T1 ok, T3 sin plazas suficientes)
        final Matricula m2 = servicio.crearMatricula("E2", 0f);
        servicio.anadirLinea(m2, "T1", 1);
        servicio.anadirLinea(m2, "T3", 5);
        esperarError("confirmar sin plazas suficientes", IllegalStateException.class,
                () -> servicio.confirmarMatricula(m2));
        comprobar("m2 sigue sin confirmar", !m2.isConfirmada());
        comprobar("T1 no ha cambiado (atomicidad)", plazasLibres(servicio, "Yoga") == 8);

        // 7. Matrícula 3: dos líneas del mismo taller que juntas superan las plazas
        final Matricula m3 = servicio.crearMatricula("E2", 0f);
        servicio.anadirLinea(m3, "T3", 2);
        servicio.anadirLinea(m3, "T3", 1);    // 3 plazas pedidas, solo hay 2
        esperarError("dos líneas del mismo taller suman más que las plazas", IllegalStateException.class,
                () -> servicio.confirmarMatricula(m3));
        comprobar("T3 sigue con 2 plazas", plazasLibres(servicio, "Cocina") == 2);

        // 8. Matrícula 4: confirma justo las plazas disponibles
        final Matricula m4 = servicio.crearMatricula("E2", 0f);
        servicio.anadirLinea(m4, "T3", 2);    // 2 x 15 = 30
        servicio.confirmarMatricula(m4);
        comprobar("T3 se queda sin plazas", plazasLibres(servicio, "Cocina") == 0);

        // 9. Estados y valores prohibidos
        esperarError("confirmar dos veces", IllegalStateException.class,
                () -> servicio.confirmarMatricula(m4));
        esperarError("añadir línea a matrícula confirmada", IllegalStateException.class,
                () -> servicio.anadirLinea(m4, "T1", 1));
        final Matricula vacia = servicio.crearMatricula("E1", 0f);
        esperarError("confirmar matrícula sin líneas", IllegalStateException.class,
                () -> servicio.confirmarMatricula(vacia));
        esperarError("descuento mayor que 1", IllegalArgumentException.class,
                () -> servicio.crearMatricula("E1", 1.5f));
        esperarError("línea con 0 plazas", IllegalArgumentException.class,
                () -> servicio.anadirLinea(vacia, "T1", 0));
        esperarError("matrícula de estudiante inexistente", IllegalArgumentException.class,
                () -> servicio.crearMatricula("E99", 0f));

        // 10. Consultas de matrículas y recaudación
        comprobar("E1 tiene 1 matrícula confirmada", servicio.matriculasConfirmadasDe("E1").size() == 1);
        comprobar("E2 tiene 1 matrícula confirmada", servicio.matriculasConfirmadasDe("E2").size() == 1);
        comprobar("total recaudado = 93 (63 + 30)", casiIgual(servicio.totalRecaudado(), 93f));

        // 11. Eliminación restringida
        esperarError("eliminar taller con matrícula confirmada", IllegalStateException.class,
                () -> servicio.eliminarTaller("T1"));
        servicio.altaTaller("T4", "Teatro", "Arte", 10f, 3);
        servicio.eliminarTaller("T4");
        comprobar("taller sin matrículas se elimina", servicio.listarTalleres().size() == 3);

        // 11.1 Áreas: igualdad sin distinguir mayúsculas
        comprobar("áreas 'Salud' y 'SALUD' son iguales",
                new areaTaller("Salud").equals(new areaTaller("SALUD")));
        comprobar("áreas iguales tienen el mismo hashCode",
                new areaTaller("Salud").hashCode() == new areaTaller("SALUD").hashCode());
        comprobar("el área ignora espacios en los extremos",
                new areaTaller("  Salud ").equals(new areaTaller("salud")));
        comprobar("áreas distintas no son iguales",
                !new areaTaller("Salud").equals(new areaTaller("Arte")));
        comprobar("el taller Yoga tiene el área 'salud'",
                servicio.buscarTalleresPorNombre("Yoga").get(0).getArea().equals(new areaTaller("salud")));
        esperarError("área vacía", IllegalArgumentException.class,
                () -> new areaTaller("   "));
        esperarError("taller con área vacía", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", "  ", 10f, 1));
        esperarError("taller con área nula", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", null, 10f, 1));

        // 11.2 Límites en el alta de talleres
        esperarError("taller con precio infinito", IllegalArgumentException.class,
                () -> servicio.altaTaller("T9", "X", "Arte", Float.POSITIVE_INFINITY, 1));
        servicio.altaTaller("T7", "Gratis", "Arte", 0f, 0);
        comprobar("taller con precio 0 y 0 plazas es válido", plazasLibres(servicio, "Gratis") == 0);
        esperarError("restar plazas a un taller que tiene 0", IllegalArgumentException.class,
                () -> servicio.ajustarPlazas("T7", -1));
        servicio.eliminarTaller("T7");
        comprobar("T7 eliminado, vuelve a haber 3 talleres", servicio.listarTalleres().size() == 3);

        // 11.3 Ids: espacios, nulos, vacíos e inexistentes
        servicio.altaTaller("  T5  ", "Danza", "Arte", 10f, 2);
        comprobar("alta con id con espacios: ahora hay 4 talleres", servicio.listarTalleres().size() == 4);
        esperarError("id duplicado aunque el otro tenga espacios", IllegalArgumentException.class,
                () -> servicio.altaTaller("T5", "Otra", "Arte", 10f, 1));
        servicio.ajustarPlazas(" T5 ", 1);
        comprobar("ajustar plazas buscando con espacios (2 + 1 = 3)", plazasLibres(servicio, "Danza") == 3);
        servicio.eliminarTaller(" T5 ");
        comprobar("eliminar con espacios en el id", servicio.listarTalleres().size() == 3);
        esperarError("eliminar un taller ya eliminado", IllegalArgumentException.class,
                () -> servicio.eliminarTaller("T4"));
        esperarError("eliminar un taller que nunca existió", IllegalArgumentException.class,
                () -> servicio.eliminarTaller("T99"));
        esperarError("ajustar plazas con id inexistente", IllegalArgumentException.class,
                () -> servicio.ajustarPlazas("T99", 1));
        esperarError("ajustar plazas con id vacío", IllegalArgumentException.class,
                () -> servicio.ajustarPlazas("   ", 1));
        esperarError("ajustar plazas con id nulo", IllegalArgumentException.class,
                () -> servicio.ajustarPlazas(null, 1));
        comprobar("matrículas de E1 buscando con espacios", servicio.matriculasConfirmadasDe(" E1 ").size() == 1);
        esperarError("matrículas de un estudiante nulo", IllegalArgumentException.class,
                () -> servicio.matriculasConfirmadasDe(null));

        // 11.4 Actualización de precio
        esperarError("precio negativo al actualizar", IllegalArgumentException.class,
                () -> servicio.actualizarPrecio("T2", -5f));
        esperarError("precio NaN al actualizar", IllegalArgumentException.class,
                () -> servicio.actualizarPrecio("T2", Float.NaN));
        esperarError("precio infinito al actualizar", IllegalArgumentException.class,
                () -> servicio.actualizarPrecio("T2", Float.POSITIVE_INFINITY));
        servicio.actualizarPrecio("T2", 0f);   // 0 es válido
        comprobar("precio 0 aceptado",
                casiIgual(servicio.buscarTalleresPorNombre("Pintura").get(0).getPrecioPlaza(), 0f));
        servicio.actualizarPrecio("T2", 30f);  // se restaura para los casos siguientes
        esperarError("actualizar precio de un taller inexistente", IllegalArgumentException.class,
                () -> servicio.actualizarPrecio("T99", 10f));

        // 11.5 Búsquedas
        comprobar("búsqueda sin resultados devuelve lista vacía", servicio.buscarTalleresPorNombre("zzz").isEmpty());
        comprobar("buscar texto vacío devuelve todos los talleres",
                servicio.buscarTalleresPorNombre("").size() == servicio.listarTalleres().size());
        comprobar("buscar texto vacío devuelve todos los estudiantes",
                servicio.buscarEstudiantesPorNombre("").size() == servicio.listarEstudiantes().size());
        esperarError("buscar taller con texto nulo", IllegalArgumentException.class,
                () -> servicio.buscarTalleresPorNombre(null));
        esperarError("buscar estudiante con texto nulo", IllegalArgumentException.class,
                () -> servicio.buscarEstudiantesPorNombre(null));

        // 11.6 Colecciones inmutables
        esperarError("el listado de estudiantes no se puede modificar", UnsupportedOperationException.class,
                () -> servicio.listarEstudiantes().clear());
        esperarError("la búsqueda de talleres no se puede modificar", UnsupportedOperationException.class,
                () -> servicio.buscarTalleresPorNombre("Yoga").clear());
        esperarError("las matrículas confirmadas no se pueden modificar", UnsupportedOperationException.class,
                () -> servicio.matriculasConfirmadasDe("E1").clear());
        esperarError("las líneas de la matrícula no se pueden modificar", UnsupportedOperationException.class,
                () -> m1.getLineas().clear());
        comprobar("m1 conserva sus 2 líneas", m1.getLineas().size() == 2);
        comprobar("la línea de Yoga conserva el precio capturado (20)",
                casiIgual(m1.getLineas().get(0).getPrecioAplicado(), 20f));
        comprobar("pero el taller Yoga ya cuesta 25",
                casiIgual(m1.getLineas().get(0).getTaller().getPrecioPlaza(), 25f));

        // 11.7 Descuentos en los extremos y valores no válidos
        final Matricula sinDescuento = servicio.crearMatricula("E1", 0f);
        servicio.anadirLinea(sinDescuento, "T2", 2);   // 2 x 30 = 60
        comprobar("descuento 0: con descuento = bruto = 60",
                casiIgual(sinDescuento.getImporteBruto(), 60f)
                        && casiIgual(sinDescuento.getImporteConDescuento(), 60f));

        final Matricula todoDescuento = servicio.crearMatricula("E1", 1f);
        servicio.anadirLinea(todoDescuento, "T2", 2);  // 60 bruto
        comprobar("descuento 1: bruto 60 y con descuento 0",
                casiIgual(todoDescuento.getImporteBruto(), 60f)
                        && casiIgual(todoDescuento.getImporteConDescuento(), 0f));

        final Matricula mitad = servicio.crearMatricula("E1", 0.5f);
        servicio.anadirLinea(mitad, "T2", 1);          // 1 x 30 = 30
        servicio.anadirLinea(mitad, "T3", 2);          // 2 x 15 = 30
        comprobar("descuento 0,5: bruto 60 y con descuento 30",
                casiIgual(mitad.getImporteBruto(), 60f)
                        && casiIgual(mitad.getImporteConDescuento(), 30f));

        esperarError("descuento NaN", IllegalArgumentException.class,
                () -> servicio.crearMatricula("E1", Float.NaN));
        esperarError("descuento infinito", IllegalArgumentException.class,
                () -> servicio.crearMatricula("E1", Float.POSITIVE_INFINITY));
        esperarError("descuento negativo", IllegalArgumentException.class,
                () -> servicio.crearMatricula("E1", -0.1f));
        comprobar("las matrículas pendientes no cambian el total recaudado",
                casiIgual(servicio.totalRecaudado(), 93f));

        // 11.8 Argumentos nulos o incorrectos en matrículas
        esperarError("crear matrícula con estudiante nulo", IllegalArgumentException.class,
                () -> servicio.crearMatricula(null, 0f));
        esperarError("añadir línea a una matrícula nula", IllegalArgumentException.class,
                () -> servicio.anadirLinea(null, "T1", 1));
        esperarError("añadir línea de un taller inexistente", IllegalArgumentException.class,
                () -> servicio.anadirLinea(vacia, "T99", 1));
        esperarError("añadir línea con plazas negativas", IllegalArgumentException.class,
                () -> servicio.anadirLinea(vacia, "T1", -1));
        esperarError("confirmar una matrícula nula", IllegalArgumentException.class,
                () -> servicio.confirmarMatricula(null));

        // 11.9 Un servicio nuevo: sin estado compartido y casos límite
        final GestionTalleresServicio otro = new GestionTalleresServicio();
        comprobar("servicio nuevo: sin talleres ni estudiantes",
                otro.listarTalleres().isEmpty() && otro.listarEstudiantes().isEmpty());
        comprobar("servicio nuevo: total recaudado 0", casiIgual(otro.totalRecaudado(), 0f));
        otro.altaTaller("T1", "Teatro", "Arte", 10f, 4);   // mismo id que en 'servicio'
        otro.altaEstudiante("E1", "Eva", "");              // teléfono vacío: se acepta (solo se exige no nulo)
        comprobar("los dos servicios no comparten datos",
                otro.listarTalleres().size() == 1 && servicio.listarTalleres().size() == 3);
        esperarError("estudiante con teléfono nulo", IllegalArgumentException.class,
                () -> otro.altaEstudiante("E2", "Pau", null));
        esperarError("estudiante con nombre vacío", IllegalArgumentException.class,
                () -> otro.altaEstudiante("E2", "  ", "1"));
        esperarError("estudiante con id vacío", IllegalArgumentException.class,
                () -> otro.altaEstudiante("  ", "Pau", "1"));

        final Matricula pendiente = otro.crearMatricula("E1", 0f);
        otro.anadirLinea(pendiente, "T1", 2);
        comprobar("una matrícula pendiente no suma en el total", casiIgual(otro.totalRecaudado(), 0f));
        comprobar("E1 sin matrículas confirmadas", otro.matriculasConfirmadasDe("E1").isEmpty());

        final Matricula limite = otro.crearMatricula("E1", 0f);
        otro.anadirLinea(limite, "T1", 1);
        otro.anadirLinea(limite, "T1", 3);                 // 1 + 3 = 4 = plazas libres: justo en el límite
        otro.confirmarMatricula(limite);
        comprobar("confirmar justo con las plazas libres (1 + 3 = 4)",
                limite.isConfirmada() && plazasLibres(otro, "Teatro") == 0);
        comprobar("total recaudado = 40", casiIgual(otro.totalRecaudado(), 40f));
        otro.actualizarPrecio("T1", 99f);
        comprobar("cambiar el precio tras confirmar no cambia el total", casiIgual(otro.totalRecaudado(), 40f));
        esperarError("la pendiente ya no cabe tras la otra confirmación", IllegalStateException.class,
                () -> otro.confirmarMatricula(pendiente));

        otro.altaTaller("T2", "Danza", "Arte", 5f, 3);
        final Matricula conT2 = otro.crearMatricula("E1", 0f);
        otro.anadirLinea(conT2, "T2", 1);
        otro.eliminarTaller("T2");                         // solo está en una matrícula pendiente
        comprobar("taller solo en matrícula pendiente se puede eliminar", otro.listarTalleres().size() == 1);

        // 12. Estado final
        System.out.println();
        System.out.println("---- Estado final ----");
        for (Taller taller : servicio.listarTalleres()) {
            System.out.println(taller);
        }
        for (Estudiante estudiante : servicio.listarEstudiantes()) {
            System.out.println(estudiante);
        }
        System.out.println(m1);

        System.out.println();
        System.out.println(fallos == 0 ? "Todas las comprobaciones correctas" : "Fallos: " + fallos);
    }
}
