package co.edu.uniajc.academico;

import co.edu.uniajc.academico.controlador.ControladorAutenticacion;
import co.edu.uniajc.academico.servicio.ServicioAutenticacion;
import co.edu.uniajc.academico.vista.VentanaInicioSesion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Aplicacion {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            co.edu.uniajc.academico.vista.Estilo.aplicar();
            ControladorAutenticacion autenticacion = new ControladorAutenticacion(new ServicioAutenticacion());
            try {
                autenticacion.prepararAdministrador(); // crea admin / Admin123* (hasheada) si no hay usuarios
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar a la base de datos.\nRevise config.properties y que sql/schema.sql esté ejecutado.\n\n"
                                + ex.getMessage(), "Error de conexión", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new VentanaInicioSesion(autenticacion).setVisible(true);
        });
    }
}
