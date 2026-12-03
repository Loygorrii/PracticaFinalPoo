package dominio;

import java.util.Locale;
import util.Validaciones;


public class Taller { // en taller meter areatematica
    private final String id;
    private final String nombre;
    private final areaTaller area;
    private float precioPlaza; // float, Float.isNaN y Float.isInfinite
    private int plazasLibres;


    

    public Taller(String id, String nombre, areaTaller area, float precioPlaza, int plazasLibres){
        Validaciones.cadenaNoVacia(id, "id");
        Validaciones.cadenaNoVacia(nombre, "nombre");
        Validaciones.noNulo(area, "area");
        Validaciones.floatNoNegativo(precioPlaza, "precioPlaza");
        Validaciones.enteroNoNegativo(plazasLibres, "plazaLibres");

        this.id = id.trim();
        this.nombre = nombre.trim();
        this.area = area;
        this.precioPlaza = precioPlaza;
        this.plazasLibres = plazasLibres;
    }

    public String getId() { // con los gets capturamos toda la información que nos hace falta.
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public areaTaller getArea() {
        return area;
    }

    public float getPrecioPlaza() {
        return precioPlaza;
    }

    public void setPlazasLibres(int plazasLibres) { // no tiene ningun uso esto, habria que mirarlo bien, para mi tiene sentido pero no sé
        this.plazasLibres = plazasLibres;
    }


    public int getPlazasLibres() {
        return plazasLibres;
    }

    public void ajustarPlazas(int flag) { // incremeta o decrementa la flag (flag porq no sé como llamarlo) segun si son mas o menos plazas pero sin dejarlas a cero
        int nuevas = Math.addExact(plazasLibres, flag); // lo anterior: plazasLibres + flag;
        Validaciones.enteroNoNegativo(nuevas, "plazasLibres");
        plazasLibres = nuevas;
    }

    public void actualizarPrecio(float nuevoPrecio){ // cambia el precio por plaza, no afecta a las líneas de matricula ya creadas.
        Validaciones.floatNoNegativo(nuevoPrecio, "precioPlaza");
        this.precioPlaza = nuevoPrecio;
    }

    public boolean nombreContiene(String texto){ // para consultar por nombre, no distingue mayusculas.
        Validaciones.noNulo(texto, "texto");
        return nombre.toLowerCase(Locale.ROOT).contains(texto.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s) %.2f € / %d plazas", id, nombre, area, precioPlaza, plazasLibres); // T1 - yoga (salud) 25,5€ / 10 plazas --- ejemplo de lo que puede devolver.
    }


}

