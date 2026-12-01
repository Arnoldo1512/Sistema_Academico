package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorDocente;
import co.edu.uniajc.academico.controlador.ControladorMateria;
import co.edu.uniajc.academico.controlador.ControladorPrograma;
import co.edu.uniajc.academico.modelo.Docente;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.modelo.Programa;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class PanelMateria extends PanelGestion {
    private final ControladorMateria controlador;
    private final ControladorPrograma programas;
    private final ControladorDocente docentes;
    private final JTextField nombre = new JTextField(25);
    private final JTextField creditos = new JTextField(5);
    private final JComboBox<Integer> semestre = new JComboBox<>();
    private final JComboBox<Programa> programa = new JComboBox<>();
    private final JComboBox<Docente> docente = new JComboBox<>();
    private List<Materia> registros = List.of();
    private List<Programa> listaProgramas = List.of();
    private List<Docente> listaDocentes = List.of();

    public PanelMateria(ControladorMateria controlador, ControladorPrograma programas, ControladorDocente docentes) {
        super("ID", "Código", "Nombre", "Créditos", "Programa", "Semestre", "Docente");
        this.controlador = controlador;
        this.programas = programas;
        this.docentes = docentes;
        agregarCampo("Nombre", nombre);
        agregarCampo("Créditos", creditos);
        agregarCampo("Programa", programa);
        agregarCampo("Semestre", semestre);
        programa.addActionListener(e -> cargarSemestres());
        agregarCampo("Docente encargado", docente);
    }

    @Override protected Runnable prepararCombos() {
        listaProgramas = programas.programasParaCombo();
        listaDocentes = docentes.listar();
        List<Docente> conVacio = new ArrayList<>();
        conVacio.add(null); // opción "sin docente"
        conVacio.addAll(listaDocentes);
        return () -> { programa.setModel(new DefaultComboBoxModel<>(listaProgramas.toArray(new Programa[0]))); docente.setModel(new DefaultComboBoxModel<>(conVacio.toArray(new Docente[0]))); };
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        return registros.stream().map(m -> new Object[]{m.id(), m.codigo(), m.nombre(), m.creditos(),
                nombrePrograma(m.programaId()), m.semestre(), nombreDocente(m.docenteId())}).toList();
    }

    private String nombrePrograma(int id) {
        return listaProgramas.stream().filter(p -> p.id() == id).map(Programa::nombre).findFirst().orElse("");
    }

    private String nombreDocente(Integer id) {
        if (id == null) return "";
        return listaDocentes.stream().filter(d -> d.id() == id).map(Docente::toString).findFirst().orElse("");
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(m -> m.id() == id).findFirst().ifPresent(m -> {
            nombre.setText(m.nombre());
            creditos.setText(String.valueOf(m.creditos()));
            seleccionarEn(programa, p -> p.id() == m.programaId());
            semestre.setSelectedItem(m.semestre());
            if (m.docenteId() == null) docente.setSelectedIndex(0);
            else seleccionarEn(docente, d -> d.id() == m.docenteId());
        });
    }

    @Override protected void alGuardar(Integer id) {
        Programa p = (Programa) programa.getSelectedItem();
        Docente d = (Docente) docente.getSelectedItem();
        if (d == null) throw new co.edu.uniajc.academico.excepcion.ExcepcionServicio("Seleccione el docente encargado de la materia para permitir su matrícula.");
        controlador.guardar(id, "", nombre.getText(), creditos.getText(),
                p == null ? null : p.id(), d == null ? null : d.id(), semestre.getSelectedItem() == null ? 0 : (Integer) semestre.getSelectedItem());
    }

    private void cargarSemestres() {
        Programa p = (Programa) programa.getSelectedItem();
        semestre.removeAllItems();
        if (p != null) for (int i = 1; i <= p.semestres(); i++) semestre.addItem(i);
    }

    @Override protected void alEliminar(int id) { controlador.eliminar(id); }

    @Override protected void limpiarCampos() {
        nombre.setText("");
        creditos.setText("");
    }
}
