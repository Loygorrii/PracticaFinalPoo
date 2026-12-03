package repositorios;


import dominio.Matricula;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import util.Validaciones;


public class MatriculaRepositorio implements Interfaz<Matricula> {
    private final List<Matricula> matriculas = new ArrayList<>();

    public void anadir(Matricula matricula) {
        Validaciones.noNulo(matricula, "matrícula");
        matriculas.add(matricula);
    }

    @Override
    public List<Matricula> listar() {
        return Collections.unmodifiableList(new ArrayList<>(matriculas));
    }
}
