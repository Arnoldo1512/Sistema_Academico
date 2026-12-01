package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorEstudiante;
import co.edu.uniajc.academico.controlador.ControladorPrograma;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Programa;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class PanelEstudiante extends PanelGestion {
    private final ControladorEstudiante controlador;
    private final ControladorPrograma programas;
    private final JTextField nombres = new JTextField(25);
    private final JTextField apellidos = new JTextField(25);
    private final JTextField email = new JTextField(25);
    private final JComboBox<Integer> semestre = new JComboBox<>();
    private final JComboBox<Programa> programa = new JComboBox<>();
    private List<Estudiante> registros = List.of();

    public PanelEstudiante(ControladorEstudiante controlador, ControladorPrograma programas) {
        super("ID", "Código", "Nombres", "Apellidos", "Email", "Programa", "Semestre");
        this.controlador = controlador;
        this.programas = programas;
        agregarCampo("Nombres", nombres);
        agregarCampo("Apellidos", apellidos);
        agregarCampo("Email", email);
        agregarCampo("Programa", programa);
        agregarCampo("Semestre", semestre);
        programa.addActionListener(e -> cargarSemestres());
    }

    /** El combobox se llena con el función almacenada fn_listar_programas. */
    @Override protected Runnable prepararCombos() {
        Programa[] datos = programas.programasParaCombo().toArray(new Programa[0]);
        return () -> programa.setModel(new DefaultComboBoxModel<>(datos));
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        return registros.stream().map(e -> new Object[]{e.id(), e.codigo(), e.nombres(), e.apellidos(),
                e.email(), e.programaNombre(), e.semestre()}).toList();
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(e -> e.id() == id).findFirst().ifPresent(e -> {
            nombres.setText(e.nombres());
            apellidos.setText(e.apellidos());
            email.setText(e.email());
            seleccionarEn(programa, p -> p.id() == e.programaId());
            semestre.setSelectedItem(e.semestre());
        });
    }

    @Override protected void alGuardar(Integer id) {
        Programa p = (Programa) programa.getSelectedItem();
        var credenciales = controlador.guardar(id, "", nombres.getText(), apellidos.getText(), email.getText(),
                p == null ? null : p.id(), semestre.getSelectedItem() == null ? 0 : (Integer) semestre.getSelectedItem());
        if (credenciales != null) MostrarCredenciales.mostrar(this, credenciales);
    }

    private void cargarSemestres() {
        Programa p = (Programa) programa.getSelectedItem();
        semestre.removeAllItems();
        if (p != null) for (int i = 1; i <= p.semestres(); i++) semestre.addItem(i);
    }

    @Override protected void alEliminar(int id) { controlador.eliminar(id); }

    @Override protected void limpiarCampos() {
        nombres.setText("");
        apellidos.setText("");
        email.setText("");
    }
}
