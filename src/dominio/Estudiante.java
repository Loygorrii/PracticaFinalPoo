package dominio;

import util.Validaciones; // asi metemos las validaciones donde sea sin importar donde

public class Estudiante {

    // declaro id, nombre y telefono que van a asociados al estudiante
    private final String id;
    private final String nombre;
    private final String telefono;

    // declaro estudiante y le paso sus respectivas validaciones para comprobar que los datos estén bien
    public Estudiante(String id, String nombre, String telefono){
        Validaciones.cadenaNoVacia(id, "id");
        Validaciones.cadenaNoVacia(nombre, "nombre");
        Validaciones.noNulo(telefono, "telefono"); // texto sin un formato expecifico

        this.id = id.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
    }

    // con los gets capturo la informacion de cada campo

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    // aqui se busca por nombre sin importar mayusculas y minusculas
    public boolean nombreContiene(String texto) {
        Validaciones.noNulo(texto, "texto");
        return nombre.toLowerCase(java.util.Locale.ROOT)
                .contains(texto.trim().toLowerCase(java.util.Locale.ROOT));
    }

    @Override // se muestra la informacion del id, nombre y telefono
    public String toString() {
        return id + " - " + nombre + " (" + telefono + ")"; // t1 - alvaro - 123456789
    }

}
