package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.MateriaDAO;
import co.edu.uniajc.academico.modelo.Materia;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MateriaDAOImplementacion extends BaseDAO implements MateriaDAO {
    private static final String SELECT = "SELECT id, codigo, nombre, creditos, programa_id, docente_id, semestre FROM materia";

    private static Materia map(ResultSet rs) throws SQLException {
        int docente = rs.getInt("docente_id");
        Integer docenteId = rs.wasNull() ? null : docente;
        return new Materia(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                rs.getInt("creditos"), rs.getInt("programa_id"), docenteId, rs.getInt("semestre"));
    }

    @Override public Materia insertar(Materia m) {
        return query("INSERT INTO materia(nombre, creditos, programa_id, docente_id, semestre) VALUES (?, ?, ?, ?, ?) RETURNING id, codigo, nombre, creditos, programa_id, docente_id, semestre",
                MateriaDAOImplementacion::map, m.nombre(), m.creditos(), m.programaId(), m.docenteId(), m.semestre()).get(0);
    }

    @Override public void actualizar(Materia m) {
        update("UPDATE materia SET nombre = ?, creditos = ?, programa_id = ?, docente_id = ?, semestre = ? WHERE id = ?",
                m.nombre(), m.creditos(), m.programaId(), m.docenteId(), m.semestre(), m.id());
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM materia WHERE id = ?", id);
    }

    @Override public Optional<Materia> buscarPorId(int id) {
        return query(SELECT + " WHERE id = ?", MateriaDAOImplementacion::map, id).stream().findFirst();
    }

    @Override public List<Materia> listar() {
        return query(SELECT + " ORDER BY nombre", MateriaDAOImplementacion::map);
    }

    @Override public List<Materia> listarPorPrograma(int programaId) {
        return query(SELECT + " WHERE programa_id = ? ORDER BY semestre, nombre", MateriaDAOImplementacion::map, programaId);
    }

    @Override public List<Materia> listarPorDocente(int docenteId) {
        return query(SELECT + " WHERE docente_id = ? ORDER BY nombre", MateriaDAOImplementacion::map, docenteId);
    }
}
