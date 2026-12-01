package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Programa;
import co.edu.uniajc.academico.servicio.ServicioPrograma;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

/** Traduce la entrada de la vista (texto) a objetos del modelo y delega en el servicio. */
public class ControladorPrograma {
    private final ServicioPrograma servicio;

    public ControladorPrograma(ServicioPrograma servicio) { this.servicio = servicio; }

    public List<Programa> listar() { return servicio.listar(); }
    public List<Programa> programasParaCombo() { return servicio.listarParaCombo(); }

    public void guardar(Integer id, String nombre, String semestres) {
        servicio.guardar(new Programa(id == null ? 0 : id, nombre == null ? null : nombre.trim(),
                Validador.entero(semestres, "semestres")));
    }

    public void eliminar(int id) { servicio.eliminar(id); }
}
