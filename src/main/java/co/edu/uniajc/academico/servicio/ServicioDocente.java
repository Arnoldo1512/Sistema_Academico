package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.DocenteDAO;
import co.edu.uniajc.academico.dao.implementacion.DocenteDAOImplementacion;
import co.edu.uniajc.academico.modelo.Docente;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ServicioDocente {
    private final DocenteDAO dao;

    public ServicioDocente() { this(new DocenteDAOImplementacion()); }
    public ServicioDocente(DocenteDAO dao) { this.dao = dao; }

    public Docente guardar(Docente d) {
        Validador.requerido(d.documento(), "documento");
        Validador.requerido(d.nombres(), "nombres");
        Validador.requerido(d.apellidos(), "apellidos");
        Validador.email(d.email());
        if (d.id() == 0) return dao.insertar(d);
        dao.actualizar(d);
        return d;
    }

    public void eliminar(int id) { dao.eliminar(id); }
    public List<Docente> listar() { return dao.listar(); }
}
