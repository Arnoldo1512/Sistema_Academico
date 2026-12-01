package co.edu.uniajc.academico.dao;

import co.edu.uniajc.academico.modelo.Materia;
import java.util.List;

public interface MateriaDAO extends DAOOperaciones<Materia> {
    /** Usa el función almacenada fn_listar_materias_por_programa. */
    List<Materia> listarPorPrograma(int programaId);

    List<Materia> listarPorDocente(int docenteId);
}
