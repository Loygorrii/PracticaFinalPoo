package dominio;

import java.util.Locale;
import util.Validaciones;


public class areaTaller {

    private final String nombre;

    public areaTaller(String nombre){
        Validaciones.cadenaNoVacia(nombre, "nombre del area");
        this.nombre = nombre.trim(); // valida y guarda
    }

    public String getNombre() {
        return nombre;
    }

    @Override // el override indica que reescribo un metodo heredado de object aqui la hago mia
    public boolean equals(Object o) { // el equals define cuando los areataller son los mismos.
        if (this == o) {
            return true;
        }
        if (!(o instanceof areaTaller)) {
            return false;
        }
        areaTaller otra = (areaTaller) o;
        return clave().equals(otra.clave());
    }

    @Override
    public int hashCode() { // equals y hashcode usan la misma clave normalizada, si no, rompemos el contrato entre ambos y fallarían los map/set.
        return clave().hashCode(); // hash code decide que valor hace que sean iguales o diferentes.
    }

    @Override
    public String toString() {
        return nombre;
    }

    // Forma normalizada usada para comparar sin distinguir mayúsculas
    private String clave() {
        return nombre.toLowerCase(Locale.ROOT); // localeroot, eivita tener resultados distintos segun el idioma, para comparar sin distinguir minusculas de mayusculas
    }

}
