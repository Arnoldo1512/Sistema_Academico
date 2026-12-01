package co.edu.uniajc.academico.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.edu.uniajc.academico.dao.UsuarioDAO;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.utilidades.UtilidadContrasena;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ServicioAutenticacionTest {
    private UsuarioDAO dao;
    private ServicioAutenticacion servicio;

    @BeforeEach
    void preparar() {
        dao = mock(UsuarioDAO.class);
        servicio = new ServicioAutenticacion(dao);
    }

    @Test
    void loginCorrecto() {
        Usuario u = new Usuario(1, "admin", UtilidadContrasena.hash("Clave1234"), Rol.ADMIN, null, null);
        when(dao.buscarPorUsername("admin")).thenReturn(Optional.of(u));
        assertTrue(servicio.autenticar("admin", "Clave1234").isPresent());
    }

    @Test
    void loginConClaveIncorrectaOUsuarioInexistente() {
        Usuario u = new Usuario(1, "admin", UtilidadContrasena.hash("Clave1234"), Rol.ADMIN, null, null);
        when(dao.buscarPorUsername("admin")).thenReturn(Optional.of(u));
        when(dao.buscarPorUsername("nadie")).thenReturn(Optional.empty());
        assertFalse(servicio.autenticar("admin", "mala").isPresent());
        assertFalse(servicio.autenticar("nadie", "Clave1234").isPresent());
    }

    @Test
    void registrarGuardaElHashYNoLaContrasena() {
        when(dao.buscarPorUsername("juan")).thenReturn(Optional.empty());
        when(dao.insertar(any())).thenAnswer(inv -> inv.getArgument(0));

        servicio.registrar("juan", "Clave1234", Rol.ADMINISTRATIVO, null, null);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(dao).insertar(captor.capture());
        assertNotEquals("Clave1234", captor.getValue().hashContrasena());
        assertTrue(UtilidadContrasena.verificar("Clave1234", captor.getValue().hashContrasena()));
    }

    @Test
    void registrarRechazaClaveCortaOUsuarioRepetido() {
        assertThrows(ExcepcionServicio.class, () -> servicio.registrar("juan", "corta", Rol.ADMIN, null, null));
        when(dao.buscarPorUsername("juan")).thenReturn(Optional.of(new Usuario(2, "juan", "x:y", Rol.ADMIN, null, null)));
        assertThrows(ExcepcionServicio.class, () -> servicio.registrar("juan", "Clave1234", Rol.ADMIN, null, null));
        verify(dao, never()).insertar(any());
    }

    @Test
    void profesorDebeEstarVinculadoAUnDocente() {
        when(dao.buscarPorUsername("profe")).thenReturn(Optional.empty());
        assertThrows(ExcepcionServicio.class, () -> servicio.registrar("profe", "Clave1234", Rol.PROFESOR, null, null));
        verify(dao, never()).insertar(any());
    }

    @Test
    void estudianteDebeEstarVinculadoAUnEstudiante() {
        when(dao.buscarPorUsername("est")).thenReturn(Optional.empty());
        assertThrows(ExcepcionServicio.class, () -> servicio.registrar("est", "Clave1234", Rol.ESTUDIANTE, null, null));
        verify(dao, never()).insertar(any());
    }

    @Test
    void soloSeGuardaElVinculoQueCorrespondeAlRol() {
        when(dao.buscarPorUsername("profe")).thenReturn(Optional.empty());
        when(dao.insertar(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario u = servicio.registrar("profe", "Clave1234", Rol.PROFESOR, 7, 99);

        assertEquals(7, u.docenteId());
        assertNull(u.estudianteId());
    }

    @Test
    void cambiarClaveGuardaUnHashNuevo() {
        servicio.cambiarClave(4, "NuevaClave99");
        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(dao).actualizarClave(anyInt(), hash.capture());
        assertTrue(UtilidadContrasena.verificar("NuevaClave99", hash.getValue()));
        assertThrows(ExcepcionServicio.class, () -> servicio.cambiarClave(4, "corta"));
    }

    @Test
    void nadiePuedeEliminarSuPropioUsuario() {
        assertThrows(ExcepcionServicio.class, () -> servicio.eliminar(1, 1));
        verify(dao, never()).eliminar(anyInt());
        servicio.eliminar(2, 1);
        verify(dao).eliminar(2);
    }

    @Test
    void asegurarAdminSoloCreaSiNoHayUsuarios() {
        when(dao.contar()).thenReturn(1);
        servicio.asegurarAdmin();
        verify(dao, never()).insertar(any());

        when(dao.contar()).thenReturn(0);
        when(dao.buscarPorUsername(anyString())).thenReturn(Optional.empty());
        when(dao.insertar(any())).thenAnswer(inv -> inv.getArgument(0));
        servicio.asegurarAdmin();
        verify(dao).insertar(any());
    }
}
