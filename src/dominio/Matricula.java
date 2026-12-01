//Usare un hashmap, ya que el arraylist no funciona como yo quiero, es decir, si hay 3lineas del mismo taller suma las mismas 3 tres veces

package dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Validaciones;

public class Matricula {

    private final Estudiante estudiante;
    private final float descuento;
    private final List<LineaMatricula> lineas;
    private boolean confirmada;

    public Matricula(Estudiante estudiante, float descuento){
        Validaciones.noNulo(estudiante, "estudiante");
        Validaciones.floatEnRango(descuento, 0f, 1f, "descuento");

        this.estudiante = estudiante;
        this.descuento = descuento;
        this.lineas = new ArrayList<>();
        this.confirmada = false;


    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public float getDescuento() {
        return descuento;
    }

    public boolean isConfirmada() {
        return confirmada;
    }

    public List<LineaMatricula> getLineas() { // crea una lista inmutable (de solo lectura) que devuelve una vista de los elementos de lineas
        return Collections.unmodifiableList(new ArrayList<>(lineas));
    }

    public void anadirLinea(Taller taller, int plazas) { // aqui se comprueba que la matricula este ya confirmada para indicar que no se le pueden añadir mas lineas
        if (confirmada) {
            throw new IllegalStateException("No se pueden añadir líneas a una matrícula confirmada");
        }
        lineas.add(new LineaMatricula(taller, plazas)); // la línea valida taller y plazas
    }

    public void confirmar() {
        if (confirmada) { // aqui se verifica que este ya confirmada
            throw new IllegalStateException("La matrícula ya está confirmada");
        }
        if (lineas.isEmpty()) { // aqui se verifica que no se confirmen matriculas sin lineas.
            throw new IllegalStateException("No se puede confirmar una matrícula sin líneas");
        }

        // sumar las plazas pedidas por cada taller (puede haber varias líneas del mismo taller)
        Map<Taller, Integer> plazasPorTaller = new LinkedHashMap<>();
        for (LineaMatricula linea : lineas) {
            plazasPorTaller.merge(linea.getTaller(), linea.getPlazas(), Math::addExact);
        }

        //  comprobar que hay plazas suficientes en todos
        for (Map.Entry<Taller, Integer> entrada : plazasPorTaller.entrySet()) {
            Taller taller = entrada.getKey();
            if (entrada.getValue() > taller.getPlazasLibres()) {
                throw new IllegalStateException("No hay plazas suficientes en el taller " + taller.getId()
                        + " (pedidas " + entrada.getValue() + ", libres " + taller.getPlazasLibres() + ")");
            }
        }


        for (Map.Entry<Taller, Integer> entrada : plazasPorTaller.entrySet()) {
            entrada.getKey().ajustarPlazas(-entrada.getValue());
        }
        confirmada = true;
    }

    // Suma de los importes brutos de todas las líneas.
    public float getImporteBruto() {
        float total = 0f;
        for (LineaMatricula linea : lineas) {
            total += linea.getImporteBruto();
        }
        return total;
    }

    // Suma de los importes con descuento de todas las líneas.
    public float getImporteConDescuento() {
        float total = 0f;
        for (LineaMatricula linea : lineas) {
            total += linea.getImporteConDescuento(descuento);
        }
        return total;
    }

    // Útil para la eliminación restringida de talleres
    public boolean contieneTaller(Taller taller) {
        for (LineaMatricula linea : lineas) {
            if (linea.getTaller().equals(taller)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("Matrícula de %s [%s] - %d líneas - bruto %.2f € - con descuento %.2f €",
                estudiante.getNombre(), confirmada ? "confirmada" : "pendiente",
                lineas.size(), getImporteBruto(), getImporteConDescuento());
    }
}

