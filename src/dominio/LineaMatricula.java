package dominio;

import util.Validaciones;

public class LineaMatricula {

    private final Taller taller;
    private final int plazas;
    private final float precioAplicado;

    LineaMatricula(Taller taller, int plazas){
        Validaciones.noNulo(taller, "taller");
        Validaciones.enteroMinimo(plazas, 1, "plazas");

        this.taller = taller;
        this.plazas = plazas;
        this.precioAplicado = taller.getPrecioPlaza(); // se captura ahora y no cambia nunca

    }

    public Taller getTaller() {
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

    public float getImporteConDescuento(float descuento) {
        Validaciones.floatEnRango(descuento, 0f, 1f, "descuento");
        return getImporteBruto() * (1-descuento);
    }
}
