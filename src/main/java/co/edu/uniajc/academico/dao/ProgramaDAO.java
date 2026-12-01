package co.edu.uniajc.academico.dao;

import co.edu.uniajc.academico.modelo.Programa;
import java.util.List;

public interface ProgramaDAO extends DAOOperaciones<Programa> {
    /** Usa el función almacenada fn_listar_programas (carga del combobox). */
    List<Programa> listarParaCombo();
}
