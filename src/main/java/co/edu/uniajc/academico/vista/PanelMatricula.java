package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorMatricula;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Materia;
import co.edu.uniajc.academico.modelo.Matricula;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class PanelMatricula extends PanelGestion {
    private final ControladorMatricula controlador;
    private final JComboBox<Estudiante> estudiante = new JComboBox<>();
    private final JComboBox<Materia> materia = new JComboBox<>();
    private final JTextField periodo = new JTextField("2026-2", 10);

    private List<Materia> catalogo = List.of();
    private final javax.swing.JLabel contexto = new javax.swing.JLabel("Seleccione un estudiante");
    private List<Matricula> registros = List.of();

    public PanelMatricula(ControladorMatricula controlador) {
        super("ID", "Estudiante", "Materia", "Periodo", "Docente");
        this.controlador = controlador;
        agregarCampo("Estudiante", estudiante);
        agregarCampo("Programa y semestre", contexto);
        agregarCampo("Materia", materia);
        agregarCampo("Periodo (AAAA-1 / AAAA-2)", periodo);
        configurarBotones(false, false, false);
        agregarBoton("Matricular materia", () -> { alGuardar(null); refrescar(); javax.swing.JOptionPane.showMessageDialog(this, "Materia matriculada correctamente."); });
        // Al cambiar de estudiante, el combo de materias se llena con la función almacenada
        estudiante.addActionListener(e -> ejecutar(this::cargarMaterias));

    }

    private boolean cargandoCombos;
    @Override protected Runnable prepararCombos() {
        Estudiante[] datos = controlador.estudiantes().toArray(new Estudiante[0]);
        List<Materia> todas = controlador.catalogoMaterias();
        return () -> {
            cargandoCombos = true;
            try { catalogo = todas; estudiante.setModel(new DefaultComboBoxModel<>(datos)); }
            finally { cargandoCombos = false; }
            cargarMaterias();
        };
    }

    private void cargarMaterias() {
        if (cargandoCombos) return;
        Estudiante e = (Estudiante) estudiante.getSelectedItem();
        Materia[] items = e == null ? new Materia[0] : catalogo.stream().filter(m -> m.programaId() == e.programaId() && m.semestre() == e.semestre()).toArray(Materia[]::new);
        materia.setModel(new DefaultComboBoxModel<>(items));
        contexto.setText(e == null ? "Seleccione un estudiante" : e.programaNombre() + " | Semestre " + e.semestre() + " | " + items.length + " materias");
        materia.setToolTipText(items.length == 0 ? "No hay materias registradas para este programa y semestre" : "Seleccione una materia");
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        return registros.stream().map(m -> new Object[]{m.id(), m.estudianteNombre(), m.materiaNombre(),
                m.periodo(), m.docenteNombre()}).toList();
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(m -> m.id() == id).findFirst().ifPresent(m -> {
            seleccionarEn(estudiante, e -> e.id() == m.estudianteId()); // recarga las materias
            seleccionarEn(materia, t -> t.id() == m.materiaId());
            periodo.setText(m.periodo());

        });
    }

    @Override protected void alGuardar(Integer id) {
        Estudiante e = (Estudiante) estudiante.getSelectedItem();
        Materia t = (Materia) materia.getSelectedItem();
        if (e == null) throw new co.edu.uniajc.academico.excepcion.ExcepcionServicio("Seleccione un estudiante.");
        if (t == null) throw new co.edu.uniajc.academico.excepcion.ExcepcionServicio("No hay materias para el programa y semestre del estudiante. Revise el módulo Materias.");
        controlador.inscribir(e.id(), t, periodo.getText());
    }

    @Override protected void alEliminar(int id) { controlador.eliminar(id); }

    @Override protected void limpiarCampos() {

    }
}
