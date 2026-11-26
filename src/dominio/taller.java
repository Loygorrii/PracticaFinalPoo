package dominio;


public class taller { // en taller meter areatematica
    private String id;
    private String nombre;
    private float precioPlaza; // float, Float.isNaN y Float.isInfinite
    private int plazasLibres;
    

    public taller(String id, String nombre, double precioPlaza, int plazasLibres){
        if (id == null || id.trim().isEmpty()){
            throw new IllegalArgumentException("El id es unico y ha de estar relleno");

        }

        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del taller debe estar relleno");
        }
        if (precioPlaza < 0){ // da error no se por que
            throw new IllegalArgumentException("El precio del taller debe de ser mayor que cero");
        }
        if (plazasLibres >= 0){
            throw new IllegalArgumentException("Las plazas no pueden ser 0");
        }

    }
  }

