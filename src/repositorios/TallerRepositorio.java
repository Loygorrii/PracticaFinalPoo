package repositorios;

import dominio.Taller;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import util.Validaciones;

public class TallerRepositorio {

    private final Map<String, Taller> talleres = new LinkedHashMap<>();

    public void anadir(Taller taller) {
        Validaciones.noNulo(taller, "taller");
        if (talleres.containsKey(taller.getId())) {
            throw new IllegalArgumentException("Ya existe un taller con el id " + taller.getId());
        }
        talleres.put(taller.getId(), taller);
    }
    public Optional<Taller> buscarPorId(String id) {
        Validaciones.cadenaNoVacia(id, "id");
        return Optional.ofNullable(talleres.get(id.trim()));
    }

    public void eliminar(String id) {
        Validaciones.cadenaNoVacia(id, "id");
        if (talleres.remove(id.trim()) == null) {
            throw new IllegalArgumentException("No existe un taller con el id " + id);
        }
    }

    public List<Taller> listar() {
        return Collections.unmodifiableList(new ArrayList<>(talleres.values()));
    }
}

