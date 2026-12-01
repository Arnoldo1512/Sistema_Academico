package co.edu.uniajc.academico.dao.implementacion;

import co.edu.uniajc.academico.configuracion.ConexionBD;
import co.edu.uniajc.academico.excepcion.ExcepcionDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Utilidades JDBC compartidas: cada operación abre y cierra su propia conexión. */
public abstract class BaseDAO {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> salida = new ArrayList<>();
                while (rs.next()) salida.add(mapper.map(rs));
                return salida;
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    protected int update(String sql, Object... params) {
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw error(e);
        }
    }

    /** Ejecuta un INSERT y devuelve el id autogenerado. */
    protected int insert(String sql, Object... params) {
        try (Connection c = ConexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw error(e);
        }
    }

    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    private ExcepcionDAO error(SQLException e) {
        // PostgreSQL usa SQLState clase 23 para violaciones de unicidad / llaves foráneas / checks
        boolean integridad = e instanceof SQLIntegrityConstraintViolationException
                || (e.getSQLState() != null && e.getSQLState().startsWith("23"));
        if (integridad) {
            return new ExcepcionDAO("Operación no permitida: el dato está duplicado o relacionado con otros registros.", e);
        }
        return new ExcepcionDAO("Error de base de datos: " + e.getMessage(), e);
    }
}
