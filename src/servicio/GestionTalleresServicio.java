package servicio;

import dominio.Estudiante;
import dominio.Matricula;
import dominio.Taller;
import dominio.areaTaller;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import repositorios.EstudianteRepositorio;
import repositorios.Interfaz;
import repositorios.MatriculaRepositorio;
import repositorios.TallerRepositorio;
import util.Validaciones;


public class GestionTalleresServicio {

    private final TallerRepositorio talleres;
    private final EstudianteRepositorio estudiantes;
    private final Interfaz<Matricula> matriculas;


    public GestionTalleresServicio() {
        this(new TallerRepositorio(), new EstudianteRepositorio(), new MatriculaRepositorio());

    }

    public GestionTalleresServicio(TallerRepositorio talleres,
                                   EstudianteRepositorio estudiantes,
                                   Interfaz<Matricula> matriculas) {
        Validaciones.noNulo(talleres, "repositorio de talleres");
        Validaciones.noNulo(estudiantes, "repositorio de estudiantes");
        Validaciones.noNulo(matriculas, "repositorio de matrículas");
        this.talleres = talleres;
        this.estudiantes = estudiantes;
        this.matriculas = matriculas;
    }

    // ---------- Búsqueda interna por id ----------

    private Taller obtenerTaller(String id) {
        return talleres.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el taller " + id));
    }

    private Estudiante obtenerEstudiante(String id) {
        return estudiantes.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el estudiante " + id));
    }

    // ---------- Talleres (casos 1 a 6) ----------

    public void altaTaller(String id, String nombre, String area, float precioPlaza, int plazasLibres) {
        talleres.anadir(new Taller(id, nombre, new areaTaller(area), precioPlaza, plazasLibres));
    }

    public void ajustarPlazas(String idTaller, int delta) {
        obtenerTaller(idTaller).ajustarPlazas(delta);
    }

    public void actualizarPrecio(String idTaller, float nuevoPrecio) {
        obtenerTaller(idTaller).actualizarPrecio(nuevoPrecio);
    }

    public List<Taller> buscarTalleresPorNombre(String texto) {
        List<Taller> resultado = new ArrayList<>();
        for (Taller taller : talleres.listar()) {
            if (taller.nombreContiene(texto)) {
                resultado.add(taller);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public List<Taller> listarTalleres() {
        return talleres.listar();
    }

    public void eliminarTaller(String idTaller) {
        Taller taller = obtenerTaller(idTaller);
        for (Matricula matricula : matriculas.listar()) {
            if (matricula.isConfirmada() && matricula.contieneTaller(taller)) {
                throw new IllegalStateException("No se puede eliminar el taller " + taller.getId()
                        + ": aparece en una matrícula confirmada");
            }
        }
        talleres.eliminar(taller.getId());
    }

    // ---------- Estudiantes (casos 7 a 9) ----------

    public void altaEstudiante(String id, String nombre, String telefono) {
        estudiantes.anadir(new Estudiante(id, nombre, telefono));
    }

    public List<Estudiante> buscarEstudiantesPorNombre(String texto) {
        List<Estudiante> resultado = new ArrayList<>();
        for (Estudiante estudiante : estudiantes.listar()) {
            if (estudiante.nombreContiene(texto)) {
                resultado.add(estudiante);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public List<Estudiante> listarEstudiantes() {
        return estudiantes.listar();
    }

    // ---------- Matrículas (casos 10 a 13) ----------

    public Matricula crearMatricula(String idEstudiante, float descuento) {
        Matricula matricula = new Matricula(obtenerEstudiante(idEstudiante), descuento);
        matriculas.anadir(matricula);
        return matricula;
    }

    public void anadirLinea(Matricula matricula, String idTaller, int plazas) {
        Validaciones.noNulo(matricula, "matrícula");
        matricula.anadirLinea(obtenerTaller(idTaller), plazas);
    }

    public void confirmarMatricula(Matricula matricula) {
        Validaciones.noNulo(matricula, "matrícula");
        matricula.confirmar();
    }

    public List<Matricula> matriculasConfirmadasDe(String idEstudiante) {
        Estudiante estudiante = obtenerEstudiante(idEstudiante);
        List<Matricula> resultado = new ArrayList<>();
        for (Matricula matricula : matriculas.listar()) {
            if (matricula.isConfirmada() && matricula.getEstudiante().equals(estudiante)) {
                resultado.add(matricula);
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    public float totalRecaudado() {
        float total = 0f;
        for (Matricula matricula : matriculas.listar()) {
            if (matricula.isConfirmada()) {
                total += matricula.getImporteConDescuento();
            }
        }
        return total;
    }

}


