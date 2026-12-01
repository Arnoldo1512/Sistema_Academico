package co.edu.uniajc.academico.modelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RolTest {
    @Test void historialSoloAdministrador() {
        for (Rol rol : Rol.values()) {
            if (rol == Rol.ADMIN) assertTrue(rol.puedeAcceder(Modulo.HISTORIAL_CALIFICACIONES));
            else assertFalse(rol.puedeAcceder(Modulo.HISTORIAL_CALIFICACIONES));
        }
        assertTrue(Rol.ADMIN.puedeAcceder(Modulo.CALIFICAR));
    }

    @Test
    void soloElAdminAdministraUsuarios() {
        assertTrue(Rol.ADMIN.puedeAcceder(Modulo.USUARIOS));
        assertFalse(Rol.ADMINISTRATIVO.puedeAcceder(Modulo.USUARIOS));
        assertFalse(Rol.PROFESOR.puedeAcceder(Modulo.USUARIOS));
        assertFalse(Rol.ESTUDIANTE.puedeAcceder(Modulo.USUARIOS));
    }

    @Test
    void administrativoGestionaLaInformacionAcademica() {
        assertTrue(Rol.ADMINISTRATIVO.puedeAcceder(Modulo.ESTUDIANTES));
        assertTrue(Rol.ADMINISTRATIVO.puedeAcceder(Modulo.MATRICULAS));
        assertFalse(Rol.ADMINISTRATIVO.puedeAcceder(Modulo.CALIFICAR));
    }

    @Test
    void profesorSoloVeSusMateriasYCalifica() {
        assertTrue(Rol.PROFESOR.puedeAcceder(Modulo.MIS_MATERIAS));
        assertTrue(Rol.PROFESOR.puedeAcceder(Modulo.CALIFICAR));
        assertFalse(Rol.PROFESOR.puedeAcceder(Modulo.ESTUDIANTES));
        assertFalse(Rol.PROFESOR.puedeAcceder(Modulo.MATRICULAS));
    }

    @Test
    void estudianteMatriculaYConsultaSusCalificaciones() {
        assertTrue(Rol.ESTUDIANTE.puedeAcceder(Modulo.MIS_CALIFICACIONES));
        assertTrue(Rol.ESTUDIANTE.puedeAcceder(Modulo.MIS_MATRICULAS));
        assertFalse(Rol.ESTUDIANTE.puedeAcceder(Modulo.CALIFICAR));
        assertFalse(Rol.ESTUDIANTE.puedeAcceder(Modulo.PROGRAMAS));
    }
}
