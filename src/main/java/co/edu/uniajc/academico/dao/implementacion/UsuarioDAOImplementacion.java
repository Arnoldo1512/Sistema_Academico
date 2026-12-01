package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.dao.UsuarioDAO;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOImplementacion extends BaseDAO implements UsuarioDAO {
    private static final String SELECT =
            "SELECT id, username, password_hash, rol, docente_id, estudiante_id FROM usuario";

    private static Integer entero(ResultSet rs, String columna) throws SQLException {
        int v = rs.getInt(columna);
        return rs.wasNull() ? null : v;
    }

    private static Usuario map(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                Rol.valueOf(rs.getString("rol")), entero(rs, "docente_id"), entero(rs, "estudiante_id"));
    }

    @Override public Usuario insertar(Usuario u) {
        int id = insert("INSERT INTO usuario(username, password_hash, rol, docente_id, estudiante_id) VALUES (?, ?, ?, ?, ?)",
                u.nombreUsuario(), u.hashContrasena(), u.rol().name(), u.docenteId(), u.estudianteId());
        return new Usuario(id, u.nombreUsuario(), u.hashContrasena(), u.rol(), u.docenteId(), u.estudianteId());
    }

    @Override public Optional<Usuario> buscarPorUsername(String nombreUsuario) {
        return query(SELECT + " WHERE username = ?", UsuarioDAOImplementacion::map, nombreUsuario).stream().findFirst();
    }

    @Override public List<Usuario> listar() {
        return query(SELECT + " ORDER BY username", UsuarioDAOImplementacion::map);
    }

    @Override public void actualizarClave(int id, String hashContrasena) {
        update("UPDATE usuario SET password_hash = ? WHERE id = ?", hashContrasena, id);
    }

    @Override public void eliminar(int id) {
        update("DELETE FROM usuario WHERE id = ?", id);
    }

    @Override public int contar() {
        return query("SELECT COUNT(*) FROM usuario", rs -> rs.getInt(1)).get(0);
    }
}
