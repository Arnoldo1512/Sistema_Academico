package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorDocente;
import co.edu.uniajc.academico.controlador.ControladorEstudiante;
import co.edu.uniajc.academico.controlador.ControladorUsuario;
import co.edu.uniajc.academico.modelo.Docente;
import co.edu.uniajc.academico.modelo.Estudiante;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Gestión de usuarios y roles (solo ADMIN). */
public class PanelUsuario extends PanelGestion {
    private final ControladorUsuario controlador;
    private final ControladorDocente docentes;
    private final ControladorEstudiante estudiantes;
    private final JTextField nombreUsuario = new JTextField(20);
    private final JTextField nombres = new JTextField(20);
    private final JTextField apellidos = new JTextField(20);
    private final JPasswordField clave = new JPasswordField(20);
    private final JComboBox<Rol> rol = new JComboBox<>(Rol.values());
    private final JComboBox<Docente> docente = new JComboBox<>();
    private final JComboBox<Estudiante> estudiante = new JComboBox<>();
    private List<Usuario> registros = List.of();
    private List<Docente> listaDocentes = List.of();
    private List<Estudiante> listaEstudiantes = List.of();

    public PanelUsuario(ControladorUsuario controlador, ControladorDocente docentes, ControladorEstudiante estudiantes) {
        super("ID", "Usuario", "Rol", "Vinculado a");
        this.controlador = controlador;
        this.docentes = docentes;
        this.estudiantes = estudiantes;
        nombreUsuario.setEditable(false);
        agregarCampo("Usuario automático", nombreUsuario);
        agregarCampo("Nombres (cuenta administrativa)", nombres);
        agregarCampo("Apellidos (cuenta administrativa)", apellidos);
        agregarCampo("Nueva contraseña (solo cambio)", clave);
        agregarCampo("Rol", rol);
        agregarCampo("Docente (si es Profesor)", docente);
        agregarCampo("Estudiante (si es Estudiante)", estudiante);
        agregarCampo("Nota", new JLabel("En un usuario existente, Guardar solo cambia la contraseña."));
        configurarBotones(true, true, true);
    }

    @Override protected Runnable prepararCombos() {
        listaDocentes = docentes.listar();
        List<Docente> d = new ArrayList<>();
        d.add(null);
        d.addAll(listaDocentes);


        listaEstudiantes = estudiantes.listar();
        List<Estudiante> e = new ArrayList<>();
        e.add(null);
        e.addAll(listaEstudiantes);
        return () -> { docente.setModel(new DefaultComboBoxModel<>(d.toArray(new Docente[0]))); estudiante.setModel(new DefaultComboBoxModel<>(e.toArray(new Estudiante[0]))); };
    }

    @Override protected List<Object[]> cargarFilas() {
        registros = controlador.listar();
        return registros.stream().map(u -> new Object[]{u.id(), u.nombreUsuario(), u.rol().etiqueta(), vinculo(u)}).toList();
    }

    private String vinculo(Usuario u) {
        if (u.docenteId() != null) {
            return listaDocentes.stream().filter(d -> d.id() == u.docenteId())
                    .map(Docente::toString).findFirst().orElse("");
        }
        if (u.estudianteId() != null) {
            return listaEstudiantes.stream().filter(e -> e.id() == u.estudianteId())
                    .map(Estudiante::toString).findFirst().orElse("");
        }
        return "";
    }

    @Override protected void alSeleccionar(int id) {
        registros.stream().filter(u -> u.id() == id).findFirst().ifPresent(u -> {
            nombreUsuario.setText(u.nombreUsuario());
            nombreUsuario.setEditable(false);
            clave.setText("");
            rol.setSelectedItem(u.rol());
            if (u.docenteId() == null) docente.setSelectedIndex(0);
            else seleccionarEn(docente, d -> d.id() == u.docenteId());
            if (u.estudianteId() == null) estudiante.setSelectedIndex(0);
            else seleccionarEn(estudiante, e -> e.id() == u.estudianteId());
        });
    }

    @Override protected void alGuardar(Integer id) {
        if (id == null) {
            Docente d = (Docente) docente.getSelectedItem();
            Estudiante e = (Estudiante) estudiante.getSelectedItem();
            Rol seleccionado = (Rol) rol.getSelectedItem();
            MostrarCredenciales.mostrar(this, seleccionado == Rol.ADMIN || seleccionado == Rol.ADMINISTRATIVO
                    ? controlador.generarAdministrativo(seleccionado, nombres.getText(), apellidos.getText())
                    : controlador.generar(seleccionado, d == null ? null : d.id(), e == null ? null : e.id()));
        } else {
            controlador.cambiarClave(id, clave.getPassword());
        }
    }

    @Override protected void alEliminar(int id) { controlador.eliminar(id); }

    @Override protected void limpiarCampos() {
        nombres.setText("");
        apellidos.setText("");
        nombreUsuario.setText("");
        nombreUsuario.setEditable(false);
        clave.setText("");
        rol.setSelectedIndex(0);
        if (docente.getItemCount() > 0) docente.setSelectedIndex(0);
        if (estudiante.getItemCount() > 0) estudiante.setSelectedIndex(0);
    }
}
