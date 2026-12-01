package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.EstudianteDAO;
import co.edu.uniajc.academico.dao.implementacion.EstudianteDAOImplementacion;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ServicioEstudiante {
    private final EstudianteDAO dao;

    public ServicioEstudiante() { this(new EstudianteDAOImplementacion()); }
    public ServicioEstudiante(EstudianteDAO dao) { this.dao = dao; }

    public Estudiante guardar(Estudiante e) {
        Validador.requerido(e.nombres(), "nombres");
        Validador.requerido(e.apellidos(), "apellidos");
        Validador.email(e.email());
        if (e.programaId() <= 0) throw new ExcepcionServicio("Seleccione un programa.");
        if (e.semestre() < 1) throw new ExcepcionServicio("Seleccione un semestre válido.");
        if (e.id() == 0) return dao.insertar(e);
        dao.actualizar(e);
        return e;
    }

    public void eliminar(int id) { dao.eliminar(id); }
    public List<Estudiante> listar() { return dao.listar(); }

    public Estudiante buscarPorId(int id) {
        return dao.buscarPorId(id).orElseThrow(() -> new ExcepcionServicio("El estudiante no existe."));
    }
}
