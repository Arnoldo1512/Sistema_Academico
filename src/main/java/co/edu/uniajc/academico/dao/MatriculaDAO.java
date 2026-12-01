package co.edu.uniajc.academico.dao;

import co.edu.uniajc.academico.modelo.Matricula;
import java.util.List;

public interface MatriculaDAO extends DAOOperaciones<Matricula> {
    boolean existe(int estudianteId, int materiaId, String periodo);

    /** Usa la función fn_promedio_estudiante. Devuelve null si no tiene notas. */
    Double promedioEstudiante(int estudianteId);

    List<Matricula> listarPorEstudiante(int estudianteId);

    /** Matrículas de las materias que dicta un docente. */
    List<Matricula> listarPorDocente(int docenteId);

    void actualizarNota(int matriculaId, Double nota);
    default void actualizarNota(int id, Double nota, co.edu.uniajc.academico.modelo.Usuario usuario) { actualizarNota(id, nota); }
}
