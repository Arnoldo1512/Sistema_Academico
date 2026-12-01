package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.MatriculaDAO;
import co.edu.uniajc.academico.modelo.Matricula;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MatriculaDAOImplementacion extends BaseDAO implements MatriculaDAO {
    private static final String SELECT =
            "SELECT m.id, m.estudiante_id, m.materia_id, m.periodo, m.nota, "
          + "CONCAT(e.nombres, ' ', e.apellidos) AS estudiante, t.nombre AS materia, t.semestre AS semestre, COALESCE(d.nombres || ' ' || d.apellidos, 'Sin asignar') AS docente "
          + "FROM matricula m "
          + "JOIN estudiante e ON e.id = m.estudiante_id "
          + "JOIN materia t ON t.id = m.materia_id LEFT JOIN docente d ON d.id = t.docente_id";

    private static Matricula map(ResultSet rs) throws SQLException {
        double n = rs.getDouble("nota");
        Double nota = rs.wasNull() ? null : n;
        return new Matricula(rs.getInt("id"), rs.getInt("estudiante_id"), rs.getInt("materia_id"),
                rs.getString("periodo"), nota, rs.getString("estudiante"), rs.getString("materia"), rs.getString("docente"), rs.getInt("semestre"));
    }

    @Override public Matricula insertar(Matricula m) {
        int id = insert("INSERT INTO matricula(estudiante_id, materia_id, periodo, nota) VALUES (?, ?, ?, ?)",
                m.estudianteId(), m.materiaId(), m.periodo(), m.nota());
        return new Matricula(id, m.estudianteId(), m.materiaId(), m.periodo(), m.nota(),
                m.estudianteNombre(), m.materiaNombre());
    }

    @Override public void actualizar(Matricula m) {
        update("UPDATE matricula SET estudiante_id = ?, materia_id = ?, periodo = ?, nota = ? WHERE id = ?",
                m.estudianteId(), m.materiaId(), m.periodo(), m.nota(), m.id());
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM matricula WHERE id = ?", id);
    }

    @Override public Optional<Matricula> buscarPorId(int id) {
        return query(SELECT + " WHERE m.id = ?", MatriculaDAOImplementacion::map, id).stream().findFirst();
    }

    @Override public List<Matricula> listar() {
        return query(SELECT + " ORDER BY m.periodo DESC, e.apellidos", MatriculaDAOImplementacion::map);
    }

    @Override public boolean existe(int estudianteId, int materiaId, String periodo) {
        List<Integer> r = query("SELECT COUNT(*) FROM matricula WHERE estudiante_id = ? AND materia_id = ? AND periodo = ?",
                rs -> rs.getInt(1), estudianteId, materiaId, periodo);
        return !r.isEmpty() && r.get(0) > 0;
    }

    @Override public Double promedioEstudiante(int estudianteId) {
        List<Double> r = query("SELECT fn_promedio_estudiante(?)", rs -> {
            double v = rs.getDouble(1);
            return rs.wasNull() ? null : v;
        }, estudianteId);
        return r.isEmpty() ? null : r.get(0);
    }

    @Override public List<Matricula> listarPorEstudiante(int estudianteId) {
        return query(SELECT + " WHERE m.estudiante_id = ? ORDER BY m.periodo DESC, t.nombre",
                MatriculaDAOImplementacion::map, estudianteId);
    }

    @Override public List<Matricula> listarPorDocente(int docenteId) {
        return query(SELECT + " WHERE t.docente_id = ? ORDER BY t.nombre, e.apellidos",
                MatriculaDAOImplementacion::map, docenteId);
    }

    @Override public void actualizarNota(int matriculaId, Double nota) {
        update("UPDATE matricula SET nota = ? WHERE id = ?", nota, matriculaId);
    }
    @Override public void actualizarNota(int id, Double nota, co.edu.uniajc.academico.modelo.Usuario usuario) {
        try (var c = co.edu.uniajc.academico.configuracion.ConexionBD.getConnection()) {
            c.setAutoCommit(false);
            try (var contexto = c.prepareStatement("SELECT set_config('academico.actor', ?, true)");
                 var ps = c.prepareStatement("UPDATE matricula SET nota = ? WHERE id = ?")) {
                contexto.setString(1, usuario.nombreUsuario() + " | " + usuario.rol().etiqueta());
                contexto.execute(); ps.setObject(1, nota); ps.setInt(2, id); ps.executeUpdate(); c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new co.edu.uniajc.academico.excepcion.ExcepcionDAO("No se pudo guardar la nota: " + e.getMessage(), e); }
    }
}
