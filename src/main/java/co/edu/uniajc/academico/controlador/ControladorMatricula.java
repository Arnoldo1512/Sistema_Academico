package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.modelo.Matricula;
import co.edu.uniajc.academico.servicio.ServicioEstudiante;
import co.edu.uniajc.academico.servicio.ServicioMateria;
import co.edu.uniajc.academico.servicio.ServicioMatricula;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ControladorMatricula {
    private final ServicioMatricula servicio;
    private final ServicioEstudiante estudiantes;
    private final ServicioMateria materias;

    public ControladorMatricula(ServicioMatricula servicio, ServicioEstudiante estudiantes, ServicioMateria materias) {
        this.servicio = servicio;
        this.estudiantes = estudiantes;
        this.materias = materias;
    }

    public List<Matricula> listar() { return servicio.listar(); }
    public List<Materia> catalogoMaterias() { return materias.listar(); }
    public List<Estudiante> estudiantes() { return estudiantes.listar(); }

    /** Materias del programa del estudiante (procedimiento almacenado). */
    public List<Materia> materiasDe(Estudiante e) { return materias.listarPorPrograma(e.programaId()).stream().filter(m -> m.semestre() == e.semestre()).toList(); }

    public void guardar(Integer id, Integer estudianteId, Integer materiaId, String periodo, String nota) {
        servicio.guardar(new Matricula(id == null ? 0 : id, estudianteId == null ? 0 : estudianteId,
                materiaId == null ? 0 : materiaId, periodo == null ? null : periodo.trim(),
                Validador.decimalOpcional(nota, "nota"), null, null));
    }

    public void eliminar(int id) { servicio.eliminar(id); }
    public Double promedio(int estudianteId) { return servicio.promedioEstudiante(estudianteId); }
    public List<Matricula> deEstudiante(int estudianteId) { return servicio.listarPorEstudiante(estudianteId); }
    public List<Matricula> misCalificaciones(co.edu.uniajc.academico.modelo.Usuario usuario) {
        if (usuario == null || usuario.rol() != co.edu.uniajc.academico.modelo.Rol.ESTUDIANTE || usuario.estudianteId() == null)
            throw new co.edu.uniajc.academico.excepcion.ExcepcionServicio("Acceso no autorizado.");
        return servicio.listarPorEstudiante(usuario.estudianteId());
    }
    public List<Matricula> deProfesor(int docenteId) { return servicio.listarPorDocente(docenteId); }

    /** Materias del programa del estudiante (procedimiento almacenado). */
    public List<Materia> materiasDisponibles(int estudianteId) {
        return materiasDe(estudiantes.buscarPorId(estudianteId));
    }

    public void inscribir(int estudianteId, Materia materia, String periodo) {
        if (materia == null) throw new co.edu.uniajc.academico.excepcion.ExcepcionServicio("Seleccione una materia.");
        servicio.inscribir(estudianteId, materia.id(), periodo == null ? null : periodo.trim());
    }

    public void retirar(int matriculaId, int estudianteId) { servicio.retirar(matriculaId, estudianteId); }

    public void calificar(int matriculaId, String nota, co.edu.uniajc.academico.modelo.Usuario usuario) {
        servicio.calificar(matriculaId, Validador.decimalOpcional(nota, "nota"), usuario);
    }
}
