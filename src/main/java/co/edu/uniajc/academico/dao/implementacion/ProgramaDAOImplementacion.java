package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.ProgramaDAO;
import co.edu.uniajc.academico.modelo.Programa;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProgramaDAOImplementacion extends BaseDAO implements ProgramaDAO {
    private static Programa map(ResultSet rs) throws SQLException {
        return new Programa(rs.getInt("id"), rs.getString("nombre"), rs.getInt("semestres"));
    }

    @Override public Programa insertar(Programa p) {
        int id = insert("INSERT INTO programa(nombre, semestres) VALUES (?, ?)", p.nombre(), p.semestres());
        return new Programa(id, p.nombre(), p.semestres());
    }

    @Override public void actualizar(Programa p) {
        update("UPDATE programa SET nombre = ?, semestres = ? WHERE id = ?", p.nombre(), p.semestres(), p.id());
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM programa WHERE id = ?", id);
    }

    @Override public Optional<Programa> buscarPorId(int id) {
        return query("SELECT id, nombre, semestres FROM programa WHERE id = ?", ProgramaDAOImplementacion::map, id)
                .stream().findFirst();
    }

    @Override public List<Programa> listar() {
        return query("SELECT id, nombre, semestres FROM programa ORDER BY nombre", ProgramaDAOImplementacion::map);
    }

    @Override public List<Programa> listarParaCombo() {
        return query("SELECT * FROM fn_listar_programas()", ProgramaDAOImplementacion::map);
    }
}
