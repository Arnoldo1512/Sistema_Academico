package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.servicio.ServicioAutenticacion;
import java.util.List;

/** Administración de usuarios (solo el rol ADMIN accede a esta pantalla). */
public class ControladorUsuario {
    private final ServicioAutenticacion servicio;
    private final Usuario actual;

    public ControladorUsuario(ServicioAutenticacion servicio, Usuario actual) {
        this.servicio = servicio;
        this.actual = actual;
    }

    public List<Usuario> listar() { return servicio.listar(); }

    public void crear(String nombreUsuario, char[] clave, Rol rol, Integer docenteId, Integer estudianteId) {
        servicio.registrar(nombreUsuario, new String(clave), rol, docenteId, estudianteId);
    }

    public ServicioAutenticacion.Credenciales generar(Rol rol, Integer docenteId, Integer estudianteId) { return servicio.generar(rol, rol == Rol.PROFESOR ? docenteId : null, rol == Rol.ESTUDIANTE ? estudianteId : null); }

    public ServicioAutenticacion.Credenciales generarAdministrativo(Rol rol, String nombres, String apellidos) {
        if (rol != Rol.ADMIN && rol != Rol.ADMINISTRATIVO) throw new IllegalArgumentException("Rol incorrecto.");
        return servicio.generar(rol, null, null, nombres, apellidos);
    }
    public void cambiarClave(int usuarioId, char[] clave) { servicio.cambiarClave(usuarioId, new String(clave)); }
    public void eliminar(int usuarioId) { servicio.eliminar(usuarioId, actual.id()); }
}
