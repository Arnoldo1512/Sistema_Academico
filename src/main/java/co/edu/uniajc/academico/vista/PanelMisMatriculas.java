package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorMatricula;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Materia;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 * Panel del ESTUDIANTE: consulta sus matrículas, notas y promedio, e inscribe o retira
 * materias de su propio programa. Solo opera sobre su propio id.
 */
public class PanelMisMatriculas extends PanelGestion {
    private final ControladorMatricula controlador;
    private final int estudianteId;
    private final JComboBox<Materia> materia = new JComboBox<>();
    private final javax.swing.JLabel disponibilidad = new javax.swing.JLabel();
    private final JTextField periodo = new JTextField("2026-2", 10);

    public PanelMisMatriculas(ControladorMatricula controlador, int estudianteId) {
        super("ID", "Materia", "Periodo", "Docente");
        this.controlador = controlador;
        this.estudianteId = estudianteId;
        agregarCampo("Materia de mi programa", materia);
        agregarCampo("Disponibilidad", disponibilidad);
        agregarCampo("Periodo (AAAA-1 / AAAA-2)", periodo);
        configurarBotones(false, false, false);
        agregarBoton("Inscribir materia", this::inscribir);
        agregarBoton("Retirar materia seleccionada", this::retirar);

    }

    /** El combo de materias se llena con el función almacenada fn_listar_materias_por_programa. */
    @Override protected Runnable prepararCombos() {
        Materia[] datos = controlador.materiasDisponibles(estudianteId).toArray(new Materia[0]);
        return () -> { materia.setModel(new DefaultComboBoxModel<>(datos)); disponibilidad.setText(datos.length == 0 ? "No hay materias para su programa y semestre" : datos.length + " materias de su semestre"); };
    }

    private void inscribir() {
        if (materia.getSelectedItem() == null) throw new ExcepcionServicio("No hay materias para su programa y semestre. Consulte al administrador.");
        controlador.inscribir(estudianteId, (Materia) materia.getSelectedItem(), periodo.getText());
        refrescar();
        JOptionPane.showMessageDialog(this, "Materia inscrita correctamente.", "Inscripción",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void retirar() {
        if (seleccionadoId == null) throw new ExcepcionServicio("Seleccione en la tabla la materia que desea retirar.");
        int r = JOptionPane.showConfirmDialog(this, "¿Retirar la materia seleccionada?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            controlador.retirar(seleccionadoId, estudianteId);
            limpiar();
            refrescar();
        }
    }

    @Override protected List<Object[]> cargarFilas() {
        return controlador.deEstudiante(estudianteId).stream()
                .map(m -> new Object[]{m.id(), m.materiaNombre(), m.periodo(), m.docenteNombre()}).toList();
    }

    @Override protected void alSeleccionar(int id) { }
    @Override protected void alGuardar(Integer id) { }
    @Override protected void alEliminar(int id) { }
    @Override protected void limpiarCampos() { }
}
