package dominio;

import util.Validaciones; // asi metemos las validaciones donde sea sin importar donde

public class estudiante {

    private final String id;
    private final String nombre;
    private final String telefono;


    public estudiante(String id, String nombre, String telefono){
        Validaciones.cadenaNoVacia(id, "id");
        Validaciones.cadenaNoVacia(nombre, "nombre");
        Validaciones.noNulo(telefono, "telefono"); // texto sin un formato expecifico

        this.id = id.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }
    public boolean nombreContiene(String texto) {
        Validaciones.noNulo(texto, "texto");
        return nombre.toLowerCase(java.util.Locale.ROOT)
                .contains(texto.trim().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " (" + telefono + ")"; // t1 - alvaro - 123456789
    }

}
