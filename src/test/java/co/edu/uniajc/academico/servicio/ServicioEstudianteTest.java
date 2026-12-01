package co.edu.uniajc.academico.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uniajc.academico.dao.EstudianteDAO;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Estudiante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicioEstudianteTest {
    private EstudianteDAO dao;
    private ServicioEstudiante servicio;

    @BeforeEach
    void preparar() {
        dao = mock(EstudianteDAO.class);
        servicio = new ServicioEstudiante(dao);
    }

    @Test
    void guardaEstudianteNuevoConInsertar() {
        Estudiante nuevo = new Estudiante(0, "", "Ana", "Ruiz", "ana@correo.edu.co", 1, null, 1);
        when(dao.insertar(any())).thenReturn(new Estudiante(9, "A001", "Ana", "Ruiz", "ana@correo.edu.co", 1, null, 1));

        Estudiante guardado = servicio.guardar(nuevo);

        assertEquals(9, guardado.id());
        verify(dao).insertar(nuevo);
        verify(dao, never()).actualizar(any());
    }

    @Test
    void actualizaEstudianteExistente() {
        Estudiante existente = new Estudiante(5, "A001", "Ana", "Ruiz", "ana@correo.edu.co", 1, null, 1);
        servicio.guardar(existente);
        verify(dao).actualizar(existente);
        verify(dao, never()).insertar(any());
    }

    @Test
    void rechazaEmailInvalido() {
        Estudiante malo = new Estudiante(0, "A001", "Ana", "Ruiz", "no-es-email", 1, null, 1);
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(malo));
        verify(dao, never()).insertar(any());
    }

    @Test
    void rechazaEstudianteSinPrograma() {
        Estudiante sinPrograma = new Estudiante(0, "A001", "Ana", "Ruiz", "ana@correo.edu.co", 0, null, 1);
        assertThrows(ExcepcionServicio.class, () -> servicio.guardar(sinPrograma));
    }
}
