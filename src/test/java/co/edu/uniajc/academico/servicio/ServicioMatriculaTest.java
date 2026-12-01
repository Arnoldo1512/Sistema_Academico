package co.edu.uniajc.academico.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uniajc.academico.dao.EstudianteDAO;
import co.edu.uniajc.academico.dao.MateriaDAO;
import co.edu.uniajc.academico.dao.MatriculaDAO;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.modelo.Matricula;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicioMatriculaTest {
    private MatriculaDAO dao;
    private EstudianteDAO estudianteDao;
    private MateriaDAO materiaDao;
    private ServicioMatricula servicio;

    private final Estudiante ana = new Estudiante(1, "A001", "Ana", "Ruiz", "ana@correo.edu.co", 10, "Sistemas", 1);
    private final Materia prog2 = new Materia(5, "IS101", "Programación II", 3, 10, null, 1);
    private final Materia contabilidad = new Materia(6, "CP101", "Contabilidad", 4, 20, null, 1);

    @BeforeEach
    void preparar() {
        dao = mock(MatriculaDAO.class);
        estudianteDao = mock(EstudianteDAO.class);
        materiaDao = mock(MateriaDAO.class);
        servicio = new ServicioMatricula(dao, estudianteDao, materiaDao);
        when(estudianteDao.buscarPorId(1)).thenReturn(Optional.of(ana));
        when(materiaDao.buscarPorId(5)).thenReturn(Optional.of(prog2));
        when(materiaDao.buscarPorId(6)).thenReturn(Optional.of(contabilidad));
    }

    @Test
    void matriculaValidaSeInserta() {
        Matricula m = new Matricula(0, 1, 5, "2026-2", 4.5, null, null);
        when(dao.existe(1, 5, "2026-2")).thenReturn(false);
        when(dao.insertar(m)).thenReturn(new Matricula(3, 1, 5, "2026-2", 4.5, null, null));

        assertEquals(3, servicio.guardar(m).id());
    }

    @Test
    void rechazaNotaFueraDeRango() {
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(new Matricula(0, 1, 5, "2026-2", 5.5, null, null)));
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(new Matricula(0, 1, 5, "2026-2", -1.0, null, null)));
        verify(dao, never()).insertar(any());
    }

    @Test
    void rechazaPeriodoConFormatoInvalido() {
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(new Matricula(0, 1, 5, "2026-3", null, null, null)));
    }

    @Test
    void rechazaMateriaDeOtroPrograma() {
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(new Matricula(0, 1, 6, "2026-2", null, null, null)));
    }

    @Test
    void rechazaMatriculaDuplicada() {
        when(dao.existe(1, 5, "2026-2")).thenReturn(true);
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(new Matricula(0, 1, 5, "2026-2", null, null, null)));
        verify(dao, never()).insertar(any());
    }

    @Test
    void promedioSeDelegaAlDao() {
        when(dao.promedioEstudiante(1)).thenReturn(4.2);
        assertEquals(4.2, servicio.promedioEstudiante(1));
    }

    @Test
    void profesorDuenoDeLaMateriaPuedeCalificar() {
        Materia dictada = new Materia(5, "IS101", "Programación II", 3, 10, 77, 1);
        when(materiaDao.buscarPorId(5)).thenReturn(Optional.of(dictada));
        when(dao.buscarPorId(3)).thenReturn(Optional.of(new Matricula(3, 1, 5, "2026-2", null, null, null)));

        servicio.calificar(3, 4.0, 77);

        verify(dao).actualizarNota(3, 4.0);
    }

    @Test
    void profesorNoPuedeCalificarMateriasDeOtroDocente() {
        Materia ajena = new Materia(5, "IS101", "Programación II", 3, 10, 88, 1);
        when(materiaDao.buscarPorId(5)).thenReturn(Optional.of(ajena));
        when(dao.buscarPorId(3)).thenReturn(Optional.of(new Matricula(3, 1, 5, "2026-2", null, null, null)));

        assertThrows(ExcepcionServicio.class, () -> servicio.calificar(3, 4.0, 77));
        verify(dao, never()).actualizarNota(anyInt(), any());
    }

    @Test
    void calificarRechazaNotaFueraDeRango() {
        assertThrows(ExcepcionServicio.class, () -> servicio.calificar(3, 6.0, 77));
    }

    @Test
    void estudiantePuedeInscribirMateriaDeSuPrograma() {
        when(dao.existe(1, 5, "2026-2")).thenReturn(false);
        when(dao.insertar(any())).thenAnswer(inv -> inv.getArgument(0));

        Matricula m = servicio.inscribir(1, 5, "2026-2");

        assertEquals(1, m.estudianteId());
        assertEquals(5, m.materiaId());
        verify(dao).insertar(any());
    }

    @Test
    void estudianteNoPuedeInscribirMateriaDeOtroPrograma() {
        assertThrows(ExcepcionServicio.class, () -> servicio.inscribir(1, 6, "2026-2"));
        verify(dao, never()).insertar(any());
    }

    @Test
    void estudianteNoPuedeInscribirDosVecesLaMismaMateria() {
        when(dao.existe(1, 5, "2026-2")).thenReturn(true);
        assertThrows(ExcepcionServicio.class, () -> servicio.inscribir(1, 5, "2026-2"));
    }

    @Test
    void estudiantePuedeRetirarSuMatriculaSinNota() {
        when(dao.buscarPorId(3)).thenReturn(Optional.of(new Matricula(3, 1, 5, "2026-2", null, null, null)));
        servicio.retirar(3, 1);
        verify(dao).eliminar(3);
    }

    @Test
    void estudianteNoPuedeRetirarMatriculaAjenaNiCalificada() {
        when(dao.buscarPorId(3)).thenReturn(Optional.of(new Matricula(3, 2, 5, "2026-2", null, null, null)));
        assertThrows(ExcepcionServicio.class, () -> servicio.retirar(3, 1));

        when(dao.buscarPorId(4)).thenReturn(Optional.of(new Matricula(4, 1, 5, "2026-2", 4.0, null, null)));
        assertThrows(ExcepcionServicio.class, () -> servicio.retirar(4, 1));
        verify(dao, never()).eliminar(anyInt());
    }
}
