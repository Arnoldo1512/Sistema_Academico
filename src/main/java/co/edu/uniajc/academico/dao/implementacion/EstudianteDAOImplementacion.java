package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.EstudianteDAO;
import co.edu.uniajc.academico.modelo.Estudiante;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EstudianteDAOImplementacion extends BaseDAO implements EstudianteDAO {
    private static final String SELECT =
            "SELECT e.id, e.codigo, e.nombres, e.apellidos, e.email, e.programa_id, e.semestre, p.nombre AS programa "
          + "FROM estudiante e JOIN programa p ON p.id = e.programa_id";

    private static Estudiante map(ResultSet rs) throws SQLException {
        return new Estudiante(rs.getInt("id"), rs.getString("codigo"), rs.getString("nombres"),
                rs.getString("apellidos"), rs.getString("email"), rs.getInt("programa_id"), rs.getString("programa"), rs.getInt("semestre"));
    }

    @Override public Estudiante insertar(Estudiante e) {
        return query("INSERT INTO estudiante(nombres, apellidos, email, programa_id, semestre) VALUES (?, ?, ?, ?, ?) RETURNING id, codigo, nombres, apellidos, email, programa_id, semestre, (SELECT nombre FROM programa WHERE id = programa_id) AS programa",
                EstudianteDAOImplementacion::map, e.nombres(), e.apellidos(), e.email(), e.programaId(), e.semestre()).get(0);
    }

    @Override public void actualizar(Estudiante e) {
        update("UPDATE estudiante SET nombres = ?, apellidos = ?, email = ?, programa_id = ?, semestre = ? WHERE id = ?",
                e.nombres(), e.apellidos(), e.email(), e.programaId(), e.semestre(), e.id());
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM estudiante WHERE id = ?", id);
    }

    @Override public Optional<Estudiante> buscarPorId(int id) {
        return query(SELECT + " WHERE e.id = ?", EstudianteDAOImplementacion::map, id).stream().findFirst();
    }

    @Override public List<Estudiante> listar() {
        return query(SELECT + " ORDER BY e.apellidos, e.nombres", EstudianteDAOImplementacion::map);
    }
}
