package co.edu.uniajc.academico.servicio;

import co.edu.uniajc.academico.dao.EstudianteDAO;
import co.edu.uniajc.academico.dao.MateriaDAO;
import co.edu.uniajc.academico.dao.MatriculaDAO;
import co.edu.uniajc.academico.dao.implementacion.EstudianteDAOImplementacion;
import co.edu.uniajc.academico.dao.implementacion.MateriaDAOImplementacion;
import co.edu.uniajc.academico.dao.implementacion.MatriculaDAOImplementacion;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.modelo.Matricula;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ServicioMatricula {
    private final MatriculaDAO dao;
    private final EstudianteDAO estudianteDao;
    private final MateriaDAO materiaDao;

    public ServicioMatricula() {
        this(new MatriculaDAOImplementacion(), new EstudianteDAOImplementacion(), new MateriaDAOImplementacion());
    }

    public ServicioMatricula(MatriculaDAO dao, EstudianteDAO estudianteDao, MateriaDAO materiaDao) {
        this.dao = dao;
        this.estudianteDao = estudianteDao;
        this.materiaDao = materiaDao;
    }

    public Matricula guardar(Matricula m) {
        if (m.estudianteId() <= 0) throw new ExcepcionServicio("Seleccione un estudiante.");
        if (m.materiaId() <= 0) throw new ExcepcionServicio("Seleccione una materia.");
        Validador.patron(m.periodo(), "\\d{4}-[12]",
                "El periodo debe tener formato AAAA-1 o AAAA-2 (ej. 2026-2).");
        if (m.nota() != null && (m.nota() < 0 || m.nota() > 5)) {
            throw new ExcepcionServicio("La nota debe estar entre 0.0 y 5.0.");
        }
        Estudiante e = estudianteDao.buscarPorId(m.estudianteId())
                .orElseThrow(() -> new ExcepcionServicio("El estudiante no existe."));
        Materia t = materiaDao.buscarPorId(m.materiaId())
                .orElseThrow(() -> new ExcepcionServicio("La materia no existe."));
        if (e.programaId() != t.programaId()) {
            throw new ExcepcionServicio("La materia no pertenece al programa del estudiante.");
        }
        if (m.id() == 0 && t.docenteId() == null) throw new ExcepcionServicio("La materia no tiene docente asignado.");
        if (m.id() == 0 && e.semestre() != t.semestre()) throw new ExcepcionServicio("La materia no corresponde al semestre actual del estudiante.");
        if (m.id() == 0) {
            if (dao.existe(m.estudianteId(), m.materiaId(), m.periodo())) {
                throw new ExcepcionServicio("El estudiante ya está matriculado en esa materia en ese periodo.");
            }
            return dao.insertar(m);
        }
        dao.actualizar(m);
        return m;
    }

    public void eliminar(int id) { dao.eliminar(id); }
    public List<Matricula> listar() { return dao.listar(); }
    public Double promedioEstudiante(int estudianteId) { return dao.promedioEstudiante(estudianteId); }
    public List<Matricula> listarPorEstudiante(int estudianteId) { return dao.listarPorEstudiante(estudianteId); }
    public List<Matricula> listarPorDocente(int docenteId) { return dao.listarPorDocente(docenteId); }

    /** Autoinscripción del estudiante: aplica las mismas reglas que una matrícula normal (programa, periodo, duplicados). */
    public Matricula inscribir(int estudianteId, int materiaId, String periodo) {
        return guardar(new Matricula(0, estudianteId, materiaId, periodo, null, null, null));
    }

    /** El estudiante solo puede retirar sus propias matrículas y únicamente si aún no tienen nota. */
    public void retirar(int matriculaId, int estudianteId) {
        Matricula m = dao.buscarPorId(matriculaId)
                .orElseThrow(() -> new ExcepcionServicio("La matrícula no existe."));
        if (m.estudianteId() != estudianteId) {
            throw new ExcepcionServicio("Solo puede retirar sus propias matrículas.");
        }
        if (m.nota() != null) {
            throw new ExcepcionServicio("No puede retirar una materia que ya tiene nota.");
        }
        dao.eliminar(matriculaId);
    }

    /** Un profesor solo puede calificar matrículas de las materias que dicta. */
    public void calificar(int matriculaId, Double nota, int docenteId) {
        if (nota != null && (nota < 0 || nota > 5)) {
            throw new ExcepcionServicio("La nota debe estar entre 0.0 y 5.0.");
        }
        Matricula m = dao.buscarPorId(matriculaId)
                .orElseThrow(() -> new ExcepcionServicio("La matrícula no existe."));
        Materia t = materiaDao.buscarPorId(m.materiaId())
                .orElseThrow(() -> new ExcepcionServicio("La materia no existe."));
        if (t.docenteId() == null || t.docenteId() != docenteId) {
            throw new ExcepcionServicio("Solo puede calificar las materias que usted dicta.");
        }
        dao.actualizarNota(matriculaId, nota);
    }
    public void calificar(int id, Double nota, co.edu.uniajc.academico.modelo.Usuario usuario) {
        if (usuario == null || (usuario.rol() != co.edu.uniajc.academico.modelo.Rol.ADMIN && usuario.rol() != co.edu.uniajc.academico.modelo.Rol.PROFESOR)) throw new ExcepcionServicio("Acceso no autorizado.");
        if (nota != null && (!Double.isFinite(nota) || nota < 0 || nota > 5)) throw new ExcepcionServicio("La nota debe estar entre 0.0 y 5.0.");
        Matricula m = dao.buscarPorId(id).orElseThrow(() -> new ExcepcionServicio("La matrícula no existe."));
        if (usuario.rol() != co.edu.uniajc.academico.modelo.Rol.ADMIN) {
            Materia t = materiaDao.buscarPorId(m.materiaId()).orElseThrow(() -> new ExcepcionServicio("La materia no existe."));
            if (usuario.docenteId() == null || !usuario.docenteId().equals(t.docenteId())) throw new ExcepcionServicio("Solo puede calificar sus materias.");
        }
        dao.actualizarNota(id, nota, usuario);
    }
}
