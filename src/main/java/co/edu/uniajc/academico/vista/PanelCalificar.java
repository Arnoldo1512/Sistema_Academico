package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorMatricula;
import co.edu.uniajc.academico.excepcion.ExcepcionServicio;
import co.edu.uniajc.academico.modelo.Matricula;
import java.util.List;
import javax.swing.JTextField;

/** El PROFESOR califica a los estudiantes matriculados en sus materias (solo puede editar la nota). */
public class PanelCalificar extends PanelGestion {
    private final ControladorMatricula controlador;
    private final co.edu.uniajc.academico.modelo.Usuario usuario;
    private final JTextField estudiante = new JTextField(25);
    private final JTextField materia = new JTextField(25);
    private final JTextField nota = new JTextField(6);
    private List<Matricula> registros = List.of();

    public PanelCalificar(ControladorMatricula controlador, co.edu.uniajc.academico.modelo.Usuario usuario) {
        super("ID", "Estudiante", "Materia", "Periodo", "Nota");
        this.controlador = controlador;
        tabla.getColumnModel().getColumn(4).setCellRenderer(new ColorCalificacion());
        this.usuario = usuario;
        estudiante.setEditable(false);
        materia.setEditable(false);
        agregarCampo("Estudiante", estudiante);
        agregarCampo("Materia", materia);
        agregarCampo("Nota (0.0 - 5.0)", nota);
        configurarBotones(false, true, false);
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = usuario.rol() == co.edu.uniajc.academico.modelo.Rol.ADMIN ? controlador.listar() : controlador.deProfesor(usuario.docenteId());
        return registros.stream().map(m -> new Object[]{m.id(), m.estudianteNombre(), m.materiaNombre(),
                m.periodo(), m.nota() == null ? "" : m.nota()}).toList();
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(m -> m.id() == id).findFirst().ifPresent(m -> {
            estudiante.setText(m.estudianteNombre());
            materia.setText(m.materiaNombre());
            nota.setText(m.nota() == null ? "" : String.valueOf(m.nota()));
        });
    }

    @Override protected void alGuardar(Integer id) {
        if (id == null) throw new ExcepcionServicio("Seleccione una matrícula de la tabla.");
        controlador.calificar(id, nota.getText(), usuario);
    }

    @Override protected void alEliminar(int id) { }

    @Override protected void limpiarCampos() {
        estudiante.setText("");
        materia.setText("");
        nota.setText("");
    }
}
