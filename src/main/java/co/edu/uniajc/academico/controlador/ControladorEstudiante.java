package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.servicio.ServicioEstudiante;
import java.util.List;

public class ControladorEstudiante {
    private final ServicioEstudiante servicio;

    public ControladorEstudiante(ServicioEstudiante servicio) { this.servicio = servicio; }

    public List<Estudiante> listar() { return servicio.listar(); }

    public co.edu.uniajc.academico.servicio.ServicioAutenticacion.Credenciales guardar(Integer id, String codigo, String nombres, String apellidos, String email, Integer programaId, int semestre) {
        var registro = servicio.guardar(new Estudiante(id == null ? 0 : id, codigo.trim(), nombres.trim(), apellidos.trim(),
                email.trim(), programaId == null ? 0 : programaId, null, semestre));
        if (id != null) return null;
        try { return new co.edu.uniajc.academico.servicio.ServicioAutenticacion().generar(co.edu.uniajc.academico.modelo.Rol.ESTUDIANTE, null, registro.id()); }
        catch (RuntimeException ex) { servicio.eliminar(registro.id()); throw ex; }
    }

    public void eliminar(int id) { servicio.eliminar(id); }
}
