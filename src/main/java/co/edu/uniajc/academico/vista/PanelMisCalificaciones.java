package co.edu.uniajc.academico.vista;

import co.edu.uniajc.academico.controlador.ControladorMatricula;
import co.edu.uniajc.academico.modelo.Matricula;
import co.edu.uniajc.academico.modelo.Usuario;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Consulta de solo lectura de las calificaciones del estudiante autenticado. */
public class PanelMisCalificaciones extends JPanel {
    private final ControladorMatricula controlador;
    private final Usuario usuario;
    private final JLabel resumen = new JLabel("Promedio académico: —");
    private final JLabel estado = new JLabel(" ");
    private final JButton actualizar = Estilo.boton("Actualizar");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Materia", "Docente", "Semestre", "Periodo", "Nota", "Estado"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
        @Override public Class<?> getColumnClass(int columna) {
            return columna == 2 ? Integer.class : columna == 4 ? Double.class : String.class;
        }
    };
    public PanelMisCalificaciones(ControladorMatricula controlador, Usuario usuario) {
        super(new BorderLayout(8, 12));
        this.controlador = controlador;
        this.usuario = usuario;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel cabecera = new JPanel(new BorderLayout());
        resumen.setFont(resumen.getFont().deriveFont(Font.BOLD, 19f));
        cabecera.add(resumen, BorderLayout.WEST);
        cabecera.add(actualizar, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(32);
        tabla.getColumnModel().getColumn(4).setCellRenderer(new ColorCalificacion());
        tabla.setAutoCreateRowSorter(true);
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);
        actualizar.addActionListener(e -> activar());
    }
    public void activar() {
        if (!actualizar.isEnabled()) return;
        actualizar.setEnabled(false);
        estado.setText("Cargando calificaciones...");
        new SwingWorker<List<Matricula>, Void>() {
            @Override protected List<Matricula> doInBackground() {
                return controlador.misCalificaciones(usuario);
            }
            @Override protected void done() {
                try {
                    List<Matricula> registros = get();
                    modelo.setRowCount(0);
                    for (Matricula m : registros) {
                        String situacion = m.nota() == null ? "Pendiente" : m.nota() >= 3.0 ? "Aprobada" : "Reprobada";
                        modelo.addRow(new Object[]{m.materiaNombre(), m.docenteNombre(), m.semestre(), m.periodo(), m.nota(), situacion});
                    }
                    var promedio = registros.stream().filter(m -> m.nota() != null).mapToDouble(Matricula::nota).average();
                    resumen.setText("Promedio académico: " + (promedio.isPresent() ? String.format("%.2f / 5.0", promedio.getAsDouble()) : "Sin calificaciones"));
                    estado.setText(registros.isEmpty() ? "No tiene materias matriculadas." : registros.size() + " materias matriculadas · Promedio simple de notas registradas");
                } catch (Exception ex) {
                    modelo.setRowCount(0);
                    resumen.setText("Promedio académico: —");
                    estado.setText("No se pudieron cargar las calificaciones. Intente nuevamente.");
                } finally { actualizar.setEnabled(true); }
            }
        }.execute();
    }
}
