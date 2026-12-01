package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorPrograma;
import co.edu.uniajc.academico.modelo.Programa;
import java.util.List;
import javax.swing.JTextField;

public class PanelPrograma extends PanelGestion {
    private final ControladorPrograma controlador;
    private final JTextField nombre = new JTextField(25);
    private final JTextField semestres = new JTextField(5);
    private List<Programa> registros = List.of();

    public PanelPrograma(ControladorPrograma controlador) {
        super("ID", "Nombre", "Semestres");
        this.controlador = controlador;
        agregarCampo("Nombre", nombre);
        agregarCampo("Semestres", semestres);
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        return registros.stream().map(p -> new Object[]{p.id(), p.nombre(), p.semestres()}).toList();
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(p -> p.id() == id).findFirst().ifPresent(p -> {
            nombre.setText(p.nombre());
            semestres.setText(String.valueOf(p.semestres()));
        });
    }

    @Override protected void alGuardar(Integer id) { controlador.guardar(id, nombre.getText(), semestres.getText()); }
    @Override protected void alEliminar(int id) { controlador.eliminar(id); }
    @Override protected void limpiarCampos() { nombre.setText(""); semestres.setText(""); }
}
