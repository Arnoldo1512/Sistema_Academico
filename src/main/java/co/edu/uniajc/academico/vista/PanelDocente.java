package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorDocente;
import co.edu.uniajc.academico.modelo.Docente;
import java.util.List;
import javax.swing.JTextField;

public class PanelDocente extends PanelGestion {
    private final ControladorDocente controlador;
    private final co.edu.uniajc.academico.controlador.ControladorMateria materias;
    private final JTextField documento = new JTextField(15);
    private final JTextField nombres = new JTextField(25);
    private final JTextField apellidos = new JTextField(25);
    private final JTextField email = new JTextField(25);
    private List<Docente> registros = List.of();

    public PanelDocente(ControladorDocente controlador, co.edu.uniajc.academico.controlador.ControladorMateria materias) {
        super("ID", "Documento", "Nombres", "Apellidos", "Email", "Materias y semestres");
        this.controlador = controlador;
        this.materias = materias;
        agregarCampo("Documento", documento);
        agregarCampo("Nombres", nombres);
        agregarCampo("Apellidos", apellidos);
        agregarCampo("Email", email);
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        var asignaciones = materias.listar();
        return registros.stream().map(d -> new Object[]{d.id(), d.documento(), d.nombres(), d.apellidos(), d.email(), asignaciones.stream().filter(m -> java.util.Objects.equals(m.docenteId(), d.id())).map(m -> m.nombre() + " (" + m.semestre() + "°)").collect(java.util.stream.Collectors.joining(", "))}).toList();
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(d -> d.id() == id).findFirst().ifPresent(d -> {
            documento.setText(d.documento());
            nombres.setText(d.nombres());
            apellidos.setText(d.apellidos());
            email.setText(d.email());
        });
    }

    @Override protected void alGuardar(Integer id) {
        var credenciales = controlador.guardar(id, documento.getText(), nombres.getText(), apellidos.getText(), email.getText());
        if (credenciales != null) MostrarCredenciales.mostrar(this, credenciales);
    }

    @Override protected void alEliminar(int id) { controlador.eliminar(id); }

    @Override protected void limpiarCampos() {
        documento.setText("");
        nombres.setText("");
        apellidos.setText("");
        email.setText("");
    }
}
