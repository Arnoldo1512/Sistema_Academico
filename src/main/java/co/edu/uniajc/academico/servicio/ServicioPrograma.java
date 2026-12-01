package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.ProgramaDAO;
import co.edu.uniajc.academico.dao.implementacion.ProgramaDAOImplementacion;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Programa;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ServicioPrograma {
    private final ProgramaDAO dao;

    public ServicioPrograma() { this(new ProgramaDAOImplementacion()); }
    public ServicioPrograma(ProgramaDAO dao) { this.dao = dao; }

    public Programa guardar(Programa p) {
        Validador.requerido(p.nombre(), "nombre");
        if (p.semestres() < 1 || p.semestres() > 14) {
            throw new ExcepcionServicio("Los semestres deben estar entre 1 y 14.");
        }
        if (p.id() == 0) return dao.insertar(p);
        dao.actualizar(p);
        return p;
    }

    public void eliminar(int id) { dao.eliminar(id); }
    public List<Programa> listar() { return dao.listar(); }
    public List<Programa> listarParaCombo() { return dao.listarParaCombo(); }
}
