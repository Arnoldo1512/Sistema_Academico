package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.MateriaDAO;
import co.edu.uniajc.academico.dao.implementacion.MateriaDAOImplementacion;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ServicioMateria {
    private final MateriaDAO dao;

    public ServicioMateria() { this(new MateriaDAOImplementacion()); }
    public ServicioMateria(MateriaDAO dao) { this.dao = dao; }

    public Materia guardar(Materia m) {
        Validador.requerido(m.nombre(), "nombre");
        if (m.creditos() < 1 || m.creditos() > 10) {
            throw new ExcepcionServicio("Los créditos deben estar entre 1 y 10.");
        }
        if (m.programaId() <= 0) throw new ExcepcionServicio("Seleccione un programa.");
        if (m.semestre() < 1) throw new ExcepcionServicio("Seleccione un semestre válido.");
        if (m.id() == 0) return dao.insertar(m);
        dao.actualizar(m);
        return m;
    }

    public void eliminar(int id) { dao.eliminar(id); }
    public List<Materia> listar() { return dao.listar(); }
    public List<Materia> listarPorPrograma(int programaId) { return dao.listarPorPrograma(programaId); }
    public List<Materia> listarPorDocente(int docenteId) { return dao.listarPorDocente(docenteId); }
}
