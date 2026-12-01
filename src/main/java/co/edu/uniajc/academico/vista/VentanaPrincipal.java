package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorAutenticacion;
import co.edu.uniajc.academico.controlador.ControladorDocente;
import co.edu.uniajc.academico.controlador.ControladorEstudiante;
import co.edu.uniajc.academico.controlador.ControladorMateria;
import co.edu.uniajc.academico.controlador.ControladorMatricula;
import co.edu.uniajc.academico.controlador.ControladorPrograma;
import co.edu.uniajc.academico.controlador.ControladorUsuario;
import co.edu.uniajc.academico.modelo.Modulo;
import co.edu.uniajc.academico.modelo.Rol;
import co.edu.uniajc.academico.modelo.Usuario;
import co.edu.uniajc.academico.servicio.ServicioAutenticacion;
import co.edu.uniajc.academico.servicio.ServicioDocente;
import co.edu.uniajc.academico.servicio.ServicioEstudiante;
import co.edu.uniajc.academico.servicio.ServicioMateria;
import co.edu.uniajc.academico.servicio.ServicioMatricula;
import co.edu.uniajc.academico.servicio.ServicioPrograma;
import javax.swing.*;
import java.awt.*;
import javax.swing.JTabbedPane;

/** Ventana principal: las pestañas visibles dependen del rol del usuario. */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal(Usuario usuario, ControladorAutenticacion autenticacion) {
        super("Sistema Académico - IU Antonio José Camacho  |  " + usuario.nombreUsuario()
                + " (" + usuario.rol().etiqueta() + ")");

        ServicioPrograma programaService = new ServicioPrograma();
        ServicioDocente docenteService = new ServicioDocente();
        ServicioEstudiante estudianteService = new ServicioEstudiante();
        ServicioMateria materiaService = new ServicioMateria();
        ServicioMatricula matriculaService = new ServicioMatricula();

        ControladorPrograma programas = new ControladorPrograma(programaService);
        ControladorDocente docentes = new ControladorDocente(docenteService);
        ControladorEstudiante estudiantes = new ControladorEstudiante(estudianteService);
        ControladorMateria materias = new ControladorMateria(materiaService);
        ControladorMatricula matriculas = new ControladorMatricula(matriculaService, estudianteService, materiaService);

        Rol rol = usuario.rol();
        JTabbedPane pestanas = new JTabbedPane();
        if (rol.puedeAcceder(Modulo.PROGRAMAS)) pestanas.addTab("Programas", new PanelPrograma(programas));
        if (rol.puedeAcceder(Modulo.DOCENTES)) pestanas.addTab("Docentes", new PanelDocente(docentes, materias));
        if (rol.puedeAcceder(Modulo.ESTUDIANTES)) pestanas.addTab("Estudiantes", new PanelEstudiante(estudiantes, programas));
        if (rol.puedeAcceder(Modulo.MATERIAS)) pestanas.addTab("Materias", new PanelMateria(materias, programas, docentes));
        if (rol.puedeAcceder(Modulo.MATRICULAS)) pestanas.addTab("Matrículas", new PanelMatricula(matriculas));
        if (rol.puedeAcceder(Modulo.HISTORIAL_CALIFICACIONES)) pestanas.addTab("Historial de notas", new PanelHistorialCalificaciones(usuario, matriculas));
        if (rol.puedeAcceder(Modulo.USUARIOS)) {
            pestanas.addTab("Usuarios", new PanelUsuario(
                    new ControladorUsuario(new ServicioAutenticacion(), usuario), docentes, estudiantes));
        }
        if (rol.puedeAcceder(Modulo.MIS_MATERIAS) && usuario.docenteId() != null) {
            pestanas.addTab("Mis materias", new PanelMisMaterias(materias, usuario.docenteId()));
        }
        if (rol.puedeAcceder(Modulo.CALIFICAR) && (rol == Rol.ADMIN || usuario.docenteId() != null)) {
            pestanas.addTab("Calificar", new PanelCalificar(matriculas, usuario));
        }
        if (rol.puedeAcceder(Modulo.MIS_MATRICULAS) && usuario.estudianteId() != null) {
            pestanas.addTab("Mis matrículas", new PanelMisMatriculas(matriculas, usuario.estudianteId()));
        }

        if (rol.puedeAcceder(Modulo.MIS_CALIFICACIONES) && usuario.estudianteId() != null) {
            pestanas.addTab("Mis calificaciones", new PanelMisCalificaciones(matriculas, usuario));
        }

        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Estilo.AZUL_OSCURO);
        lateral.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));
        lateral.setPreferredSize(new Dimension(210, 0));
        JLabel marca = new JLabel("SISTEMA ACADÉMICO");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 14f));
        lateral.add(marca);
        lateral.add(Box.createVerticalStrut(6));
        JLabel institucion = new JLabel("IU Antonio José Camacho");
        institucion.setForeground(new Color(185, 210, 240));
        lateral.add(institucion);
        lateral.add(Box.createVerticalStrut(32));
        JPanel contenido = new JPanel(new CardLayout());
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel titulo = new JLabel("Inicio");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        JLabel perfil = new JLabel(usuario.nombreUsuario() + "  |  " + rol.etiqueta());
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(perfil, BorderLayout.EAST);
        centro.add(cabecera, BorderLayout.NORTH);
        centro.add(contenido, BorderLayout.CENTER);
        ButtonGroup grupo = new ButtonGroup();
        int indice = 0;
        while (pestanas.getTabCount() > 0) {
            String nombre = pestanas.getTitleAt(0);
            Component panel = pestanas.getComponentAt(0);
            pestanas.removeTabAt(0);
            String tarjeta = String.valueOf(indice++);
            contenido.add(panel, tarjeta);
            JToggleButton opcion = new JToggleButton(nombre);
            opcion.setHorizontalAlignment(SwingConstants.LEFT);
            opcion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            opcion.setAlignmentX(Component.LEFT_ALIGNMENT);
            Estilo.configurar(opcion, new Color(35, 65, 102), Estilo.AZUL);
            opcion.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            opcion.setFocusPainted(false);
            opcion.setOpaque(true);
            grupo.add(opcion);
            lateral.add(opcion);
            lateral.add(Box.createVerticalStrut(4));
            opcion.addActionListener(e -> {
                titulo.setText(nombre);
                ((CardLayout) contenido.getLayout()).show(contenido, tarjeta);
                if (panel instanceof PanelGestion p) p.activar();
                if (panel instanceof PanelMisCalificaciones p) p.activar();
                if (panel instanceof PanelHistorialCalificaciones p) p.activar();
            });
            if (indice == 1) { opcion.setSelected(true); SwingUtilities.invokeLater(() -> { if (isDisplayable()) opcion.doClick(0); }); }
        }
        lateral.add(Box.createVerticalGlue());
        JButton cambiar = Estilo.boton("Cambiar contraseña");
        cambiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cambiar.setAlignmentX(Component.LEFT_ALIGNMENT);
        cambiar.addActionListener(e -> {
            JPasswordField anterior = new JPasswordField(20), nueva = new JPasswordField(20), confirmar = new JPasswordField(20);
            Object[] campos = {"Contraseña actual", anterior, "Nueva contraseña", nueva, "Confirmar contraseña", confirmar};
            if (JOptionPane.showConfirmDialog(this, campos, "Cambiar contraseña", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            try {
                if (!java.util.Arrays.equals(nueva.getPassword(), confirmar.getPassword())) throw new IllegalArgumentException("Las contraseñas no coinciden.");
                autenticacion.cambiarMiClave(usuario, anterior.getPassword(), nueva.getPassword());
                JOptionPane.showMessageDialog(this, "Contraseña actualizada.");
            } catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });
        lateral.add(cambiar);
        lateral.add(Box.createVerticalStrut(8));
        JButton salir = Estilo.boton("Cerrar sesión");
        salir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        salir.setAlignmentX(Component.LEFT_ALIGNMENT);
        salir.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Desea cerrar sesión?", "Cerrar sesión", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                contenido.removeAll();
                dispose();
                new VentanaInicioSesion(autenticacion).setVisible(true);
            }
        });
        lateral.add(salir);
        add(lateral, BorderLayout.WEST);
        add(centro, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
    }
}
