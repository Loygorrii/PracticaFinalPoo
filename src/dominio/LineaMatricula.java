package dominio;

import util.Validaciones;

public class LineaMatricula {

    private final Taller taller;
    private final int plazas;
    private final float precioAplicado;

    LineaMatricula(Taller taller, int plazas){
        Validaciones.noNulo(taller, "taller");
        Validaciones.enteroMinimo(plazas, 1, "plazas");

        this.taller = taller; // this. lo que hace es distinguir el atributo y el parametro con el mismo nombre.
        this.plazas = plazas;
        this.precioAplicado = taller.getPrecioPlaza(); // se captura ahora y no cambia nunca

    }

    public Taller getTaller() { // con los gets capturas la información
        return taller;
    }

    public int getPlazas() {
        return plazas;
    }

    public float getPrecioAplicado() {
        return precioAplicado;
    }

    public float getImporteBruto() {
        return plazas * precioAplicado;
    }

    public float getImporteConDescuento(float descuento) { // nos da el importe con descuento
        Validaciones.floatEnRango(descuento, 0f, 1f, "descuento"); // aqui uso el metodo de las validaciones para comprobar que el descuento cumple las normas.
        return getImporteBruto() * (1 - descuento);
    }
}
