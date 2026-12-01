package co.edu.uniajc.academico.dao.implementacion;
import java.util.List;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
public class HistorialCalificacionDAO extends BaseDAO {
    public List<Object[]> listar(Usuario usuario) {
        if (usuario == null || usuario.rol() != Rol.ADMIN) throw new ExcepcionServicio("Acceso no autorizado.");
        return query("SELECT estudiante, materia, docente, semestre, periodo, nota_anterior, nota_nueva, fecha, tipo, actor, matricula_id FROM historial_calificacion ORDER BY id DESC", rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getObject(4), rs.getString(5), rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getString(8), rs.getString(9), rs.getString(10), rs.getInt(11)});
    }
}
