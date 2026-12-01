package co.edu.uniajc.academico.vista;
import javax.swing.*;
import co.edu.uniajc.academico.servicio.ServicioAutenticacion.Credenciales;
final class MostrarCredenciales {
 static void mostrar(java.awt.Component padre, Credenciales c) {
 JTextArea texto = new JTextArea("Usuario: " + c.usuario() + "\nContraseña: " + c.clave() + "\nGuarde estas credenciales de forma segura.");
 texto.setEditable(false); JOptionPane.showMessageDialog(padre, texto, "Cuenta creada", JOptionPane.INFORMATION_MESSAGE);
 }
}
