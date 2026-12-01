package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.DocenteDAO;
import co.edu.uniajc.academico.modelo.Docente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DocenteDAOImplementacion extends BaseDAO implements DocenteDAO {
    private static final String SELECT = "SELECT id, documento, nombres, apellidos, email FROM docente";

    private static Docente map(ResultSet rs) throws SQLException {
        return new Docente(rs.getInt("id"), rs.getString("documento"), rs.getString("nombres"),
                rs.getString("apellidos"), rs.getString("email"));
    }

    @Override public Docente insertar(Docente d) {
        int id = insert("INSERT INTO docente(documento, nombres, apellidos, email) VALUES (?, ?, ?, ?)",
                d.documento(), d.nombres(), d.apellidos(), d.email());
        return new Docente(id, d.documento(), d.nombres(), d.apellidos(), d.email());
    }

    @Override public void actualizar(Docente d) {
        update("UPDATE docente SET documento = ?, nombres = ?, apellidos = ?, email = ? WHERE id = ?",
                d.documento(), d.nombres(), d.apellidos(), d.email(), d.id());
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM docente WHERE id = ?", id);
    }

    @Override public Optional<Docente> buscarPorId(int id) {
        return query(SELECT + " WHERE id = ?", DocenteDAOImplementacion::map, id).stream().findFirst();
    }

    @Override public List<Docente> listar() {
        return query(SELECT + " ORDER BY apellidos, nombres", DocenteDAOImplementacion::map);
    }
}
