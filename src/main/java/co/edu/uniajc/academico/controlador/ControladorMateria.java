package co.edu.uniajc.academico.controlador;

import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.servicio.ServicioMateria;
import co.edu.uniajc.academico.utilidades.Validador;
import java.util.List;

public class ControladorMateria {
    private final ServicioMateria servicio;

    public ControladorMateria(ServicioMateria servicio) { this.servicio = servicio; }

    public List<Materia> listar() { return servicio.listar(); }
    public List<Materia> materiasDelPrograma(int programaId) { return servicio.listarPorPrograma(programaId); }
    public List<Materia> materiasDeDocente(int docenteId) { return servicio.listarPorDocente(docenteId); }

    public void guardar(Integer id, String codigo, String nombre, String creditos, Integer programaId, Integer docenteId, int semestre) {
        servicio.guardar(new Materia(id == null ? 0 : id, codigo.trim(), nombre.trim(),
                Validador.entero(creditos, "créditos"), programaId == null ? 0 : programaId, docenteId, semestre));
    }

    public void eliminar(int id) { servicio.eliminar(id); }
}
