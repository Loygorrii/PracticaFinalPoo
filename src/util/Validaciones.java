package util;

// validaciones para todos los datos, de forma que es universal y en todas las clases se puedenn validar los datos

public class Validaciones {
    private Validaciones() {
    // clase de utilidades, no se instancia
    }

    // pongo el valor y el campo, para que sea reutilizable y no quede atado a un caso en concreto

    public static void noNulo(Object valor, String campo){
        if (valor == null) {
            throw new IllegalArgumentException("El campo no puede ser nulo");
        }
    }

    public static void cadenaNoVacia(String valor, String campo){
        noNulo(valor, campo);
        if (valor.trim().isEmpty()) { // el trim isempty, verifica que la cadena de caracteres no esta vacía
            throw new IllegalArgumentException("El campo no puede estar vacio");

        }
    }

    public static void floatNoNegativo(float valor, String campo) {
        if (Float.isNaN(valor) || Float.isInfinite(valor)) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número válido");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("El campo " + campo +" no puede ser negativo");
        }
    }

    public static void enteroNoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException("El campo " + campo + " no puede ser negativo");
        }
    }


    public static void enteroMinimo(int valor, int minimo, String campo) {
        if (valor < minimo) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser como mínimo " + minimo);
        }
    }


    public static void floatEnRango(float valor, float min, float max, String campo) {
        if (Float.isNaN(valor) || Float.isInfinite(valor)) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un número válido");
        }
        if (valor < min || valor > max) {
            throw new IllegalArgumentException("El campo " + campo + " debe estar entre " + min + " y " + max);
        }
    }

}
