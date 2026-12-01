package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorMateria;
import java.util.List;

/** Vista de solo lectura para el PROFESOR: las materias que dicta. */
public class PanelMisMaterias extends PanelGestion {
    private final ControladorMateria controlador;
    private final int docenteId;

    public PanelMisMaterias(ControladorMateria controlador, int docenteId) {
        super("ID", "Código", "Nombre", "Créditos", "Semestre");
        this.controlador = controlador;
        this.docenteId = docenteId;
        configurarBotones(false, false, false);
    }

    @Override protected List<Object[]> cargarFilas() {
        return controlador.materiasDeDocente(docenteId).stream()
                .map(m -> new Object[]{m.id(), m.codigo(), m.nombre(), m.creditos(), m.semestre()}).toList();
    }

    @Override protected void alSeleccionar(int id) { }
    @Override protected void alGuardar(Integer id) { }
    @Override protected void alEliminar(int id) { }
    @Override protected void limpiarCampos() { }
}
