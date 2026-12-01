package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorAutenticacion;
import co.edu.uniajc.academico.modelo.Usuario;
import java.awt.*;
import javax.swing.*;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class VentanaInicioSesion extends JFrame {
    private final ControladorAutenticacion controlador;
    private final JTextField usuario = new JTextField(16);
    private final JPasswordField clave = new JPasswordField(16);

    public VentanaInicioSesion(ControladorAutenticacion controlador) {
        super("Ingreso - Sistema Académico IU Antonio José Camacho");
        this.controlador = controlador;
        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.AZUL_OSCURO);
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        c.insets = new Insets(6, 0, 6, 0);
        JLabel titulo = new JLabel("Sistema Académico");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 27f));
        titulo.setForeground(Estilo.AZUL_OSCURO);
        c.gridy = 0; tarjeta.add(titulo, c);
        c.gridy++; tarjeta.add(new JLabel("IU Antonio José Camacho"), c);
        c.gridy++; tarjeta.add(new JLabel("Usuario"), c);
        c.gridy++; tarjeta.add(usuario, c);
        c.gridy++; tarjeta.add(new JLabel("Contraseña"), c);
        c.gridy++; tarjeta.add(clave, c);
        JButton entrar = Estilo.boton("Ingresar");
        c.gridy++; c.insets = new Insets(18, 0, 0, 0); tarjeta.add(entrar, c);
        fondo.add(tarjeta);
        setContentPane(fondo);
        entrar.addActionListener(e -> ingresar(entrar));
        getRootPane().setDefaultButton(entrar);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 480);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null);
    }

    private void ingresar(JButton entrar) {
        if (!entrar.isEnabled()) return;
        String nombre = usuario.getText();
        char[] contrasena = clave.getPassword();
        entrar.setEnabled(false);
        entrar.setText("Ingresando...");
        new SwingWorker<Usuario, Void>() {
            @Override protected Usuario doInBackground() {
                try { return controlador.iniciarSesion(nombre, contrasena); }
                finally { java.util.Arrays.fill(contrasena, '\0'); }
            }
            @Override protected void done() {
        try {
            Usuario u = get();
            new VentanaPrincipal(u, controlador).setVisible(true);
            clave.setText("");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(VentanaInicioSesion.this, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage(), "No se pudo ingresar", JOptionPane.WARNING_MESSAGE);
        } finally { entrar.setEnabled(true); entrar.setText("Ingresar"); }
            }
        }.execute();
    }
}
