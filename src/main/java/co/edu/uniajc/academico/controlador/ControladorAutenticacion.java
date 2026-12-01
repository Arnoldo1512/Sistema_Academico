package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.servicio.ServicioAutenticacion;

public class ControladorAutenticacion {
    private final ServicioAutenticacion servicio;

    public ControladorAutenticacion(ServicioAutenticacion servicio) { this.servicio = servicio; }

    public Usuario iniciarSesion(String usuario, char[] clave) {
        return servicio.autenticar(usuario, new String(clave))
                .orElseThrow(() -> new ExcepcionServicio("Usuario o contraseña incorrectos."));
    }

    public void cambiarMiClave(Usuario usuario, char[] anterior, char[] nueva) {
        if (servicio.autenticar(usuario.nombreUsuario(), new String(anterior)).isEmpty())
            throw new ExcepcionServicio("La contraseña actual es incorrecta.");
        servicio.cambiarClave(usuario.id(), new String(nueva));
    }
    public void prepararAdministrador() { servicio.asegurarAdmin(); }
}
