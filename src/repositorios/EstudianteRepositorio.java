package repositorios;

import dominio.Estudiante;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import util.Validaciones;

public class EstudianteRepositorio {
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>(); // he usado un hashmap y no un array list porq el id es único y no se puede duplicar.

    public void anadir(Estudiante estudiante) {
        Validaciones.noNulo(estudiante, "estudiante");
        if (estudiantes.containsKey(estudiante.getId())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el id " + estudiante.getId());
        }
        estudiantes.put(estudiante.getId(), estudiante);
    }

    public Optional<Estudiante> buscarPorId(String id) {
        Validaciones.cadenaNoVacia(id, "id");
        return Optional.ofNullable(estudiantes.get(id.trim()));
    }

    public void eliminar(String id) {
        Validaciones.cadenaNoVacia(id, "id");
        if (estudiantes.remove(id.trim()) == null) {
            throw new IllegalArgumentException("No existe un estudiante con el id " + id);
        }
    }

    public List<Estudiante> listar() {
        return Collections.unmodifiableList(new ArrayList<>(estudiantes.values()));
    }
}
