package co.edu.uniajc.academico.vista;
import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
public final class Estilo {
    public static final Color AZUL_OSCURO = new Color(19, 47, 82);
    public static final Color AZUL = new Color(35, 100, 177);
    public static final Color FONDO = new Color(241, 246, 252);
    private Estilo() {}
    public static JButton boton(String texto) {
        JButton b = new JButton(texto);
        Color base = texto.equals("Eliminar") || texto.startsWith("Retirar") ? new Color(160, 40, 52) : AZUL;
        if (texto.equals("Cerrar sesión")) base = new Color(160, 40, 52);
        configurar(b, base, base.darker());
        return b;
    }
    public static void configurar(AbstractButton b, Color base, Color activo) {
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        if (b instanceof JToggleButton) b.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setForeground(Color.WHITE);
        b.setBackground(base);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(base.darker()), BorderFactory.createEmptyBorder(9, 15, 9, 15)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setRolloverEnabled(true);
        b.getModel().addChangeListener(e -> b.setBackground(b.getModel().isPressed() || b.getModel().isRollover() || b.isSelected() ? activo : base));
    }
    public static void aplicar() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignorada) {}
        for (Object llave : UIManager.getDefaults().keySet()) {
            if (UIManager.get(llave) instanceof FontUIResource) UIManager.put(llave, new FontUIResource("SansSerif", Font.PLAIN, 14));
        }
        UIManager.put("Panel.background", new ColorUIResource(FONDO));
        UIManager.put("Label.foreground", new ColorUIResource(AZUL_OSCURO));
        UIManager.put("Button.background", new ColorUIResource(AZUL));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(10, 16, 10, 16));
        UIManager.put("Button.focus", new ColorUIResource(new Color(185, 210, 240)));
        UIManager.put("Table.selectionBackground", new ColorUIResource(new Color(215, 232, 250)));
        UIManager.put("Table.selectionForeground", new ColorUIResource(AZUL_OSCURO));
        UIManager.put("TableHeader.background", new ColorUIResource(AZUL_OSCURO));
        UIManager.put("TableHeader.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(190, 207, 225)), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        UIManager.put("PasswordField.border", UIManager.get("TextField.border"));
    }
}
