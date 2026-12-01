package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Docente;
import co.edu.uniajc.academico.servicio.ServicioDocente;
import java.util.List;

public class ControladorDocente {
    private final ServicioDocente servicio;

    public ControladorDocente(ServicioDocente servicio) { this.servicio = servicio; }

    public List<Docente> listar() { return servicio.listar(); }

    public co.edu.uniajc.academico.servicio.ServicioAutenticacion.Credenciales guardar(Integer id, String documento, String nombres, String apellidos, String email) {
        var registro = servicio.guardar(new Docente(id == null ? 0 : id, documento.trim(), nombres.trim(),
                apellidos.trim(), email.trim()));
        if (id != null) return null;
        try { return new co.edu.uniajc.academico.servicio.ServicioAutenticacion().generar(co.edu.uniajc.academico.modelo.Rol.PROFESOR, registro.id(), null); }
        catch (RuntimeException ex) { servicio.eliminar(registro.id()); throw ex; }
    }

    public void eliminar(int id) { servicio.eliminar(id); }
}
