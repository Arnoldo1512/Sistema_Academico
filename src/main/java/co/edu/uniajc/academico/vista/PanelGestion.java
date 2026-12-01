package co.edu.uniajc.academico.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel base de la vista: tabla + formulario + botones Nuevo/Guardar/Eliminar.
 * La primera columna de la tabla debe ser el id (Integer).
 * La vista solo recoge datos y los pasa al controlador; no contiene lógica de negocio.
 */
public abstract class PanelGestion extends JPanel {
    protected final DefaultTableModel modelo;
    protected final JTable tabla;
    private final JPanel formulario = new JPanel(new GridBagLayout());
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton btnNuevo = Estilo.boton("Nuevo");
    private final JButton btnGuardar = Estilo.boton("Guardar");
    private final JButton btnEliminar = Estilo.boton("Eliminar");
    private boolean cargando;
    private final JLabel estado = new JLabel(" ");
    private int filaForm = 0;
    protected Integer seleccionadoId = null;

    protected PanelGestion(String... columnas) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int col) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(32);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new java.awt.Color(225, 234, 245));
        tabla.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 36));
        tabla.getTableHeader().setFont(tabla.getFont().deriveFont(java.awt.Font.BOLD));
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        formulario.setBackground(java.awt.Color.WHITE);
        botones.setBackground(java.awt.Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!cargando && !e.getValueIsAdjusting() && fila >= 0) {
                int id = (Integer) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0);
                seleccionadoId = id;
                alSeleccionar(id);
            }
        });

        JButton nuevo = btnNuevo;
        JButton guardar = btnGuardar;
        JButton eliminar = btnEliminar;
        nuevo.addActionListener(e -> limpiar());
        guardar.addActionListener(e -> ejecutar(() -> {
            alGuardar(seleccionadoId);
            limpiar();
            refrescar();
        }));
        eliminar.addActionListener(e -> {
            if (seleccionadoId == null) {
                aviso("Seleccione un registro de la tabla.");
                return;
            }
            int r = JOptionPane.showConfirmDialog(this, "¿Eliminar el registro seleccionado?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                ejecutar(() -> {
                    alEliminar(seleccionadoId);
                    limpiar();
                    refrescar();
                });
            }
        });
        botones.add(nuevo);
        botones.add(guardar);
        botones.add(eliminar);
        botones.add(estado);

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(formulario, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.getViewport().setBackground(java.awt.Color.WHITE);
        add(desplazamiento, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }

    protected void agregarCampo(String etiqueta, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.gridy = filaForm++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        formulario.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(campo, c);
    }

    /** Permite que cada rol vea solo las acciones que le corresponden. */
    protected void configurarBotones(boolean nuevo, boolean guardar, boolean eliminar) {
        btnNuevo.setVisible(nuevo);
        btnGuardar.setVisible(guardar);
        btnEliminar.setVisible(eliminar);
    }

    protected void agregarBoton(String texto, Runnable accion) {
        JButton b = Estilo.boton(texto);
        b.addActionListener(e -> ejecutar(accion));
        botones.add(b);
    }

    protected <T> void seleccionarEn(JComboBox<T> combo, java.util.function.Predicate<T> coincide) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            T item = combo.getItemAt(i);
            if (item != null && coincide.test(item)) {
                if (combo.getSelectedIndex() != i) combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(combo.getItemCount() > 0 ? 0 : -1);
    }

    /** Se llama cada vez que se muestra la pestaña: recarga combos y tabla. */
    public void activar() {
        if (cargando) return;
        cargando = true;
        estado.setText("Cargando datos...");
        tabla.clearSelection();
        seleccionadoId = null;
        java.util.Map<java.awt.Component, Boolean> estados = new java.util.IdentityHashMap<>();
        for (java.awt.Component c : formulario.getComponents()) { estados.put(c, c.isEnabled()); c.setEnabled(false); }
        for (java.awt.Component c : botones.getComponents()) if (c instanceof JButton) { estados.put(c, c.isEnabled()); c.setEnabled(false); }
        tabla.setEnabled(false);
        new javax.swing.SwingWorker<Runnable, Void>() {
            private List<Object[]> filas;
            @Override protected Runnable doInBackground() {
                Runnable aplicar = prepararCombos();
                filas = cargarFilas();
                return aplicar;
            }
            @Override protected void done() {
                try {
                    Runnable aplicar = get();
                    if (!isDisplayable()) return;
                    aplicar.run();
                    mostrarFilas(filas);
                    limpiar();
                    estado.setText(" ");
                } catch (Exception ex) {
                    modelo.setRowCount(0);
                    seleccionadoId = null;
                    estado.setText("No se pudieron cargar los datos");
                    if (isShowing()) aviso(ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage());
                } finally {
                    estados.forEach(java.awt.Component::setEnabled);
                    tabla.setEnabled(true);
                    cargando = false;
                }
            }
        }.execute();
    }

    protected void refrescar() {
        mostrarFilas(cargarFilas());
    }

    private void mostrarFilas(List<Object[]> filas) {
        java.util.Vector<java.util.Vector<Object>> datos = new java.util.Vector<>();
        for (Object[] fila : filas) datos.add(new java.util.Vector<>(java.util.Arrays.asList(fila)));
        java.util.Vector<String> columnas = new java.util.Vector<>();
        for (int i = 0; i < modelo.getColumnCount(); i++) columnas.add(modelo.getColumnName(i));
        tabla.clearSelection();
        modelo.setDataVector(datos, columnas);
    }

    protected void limpiar() {
        seleccionadoId = null;
        tabla.clearSelection();
        limpiarCampos();
    }

    protected void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException ex) {
            aviso(ex.getMessage());
        }
    }

    protected void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    protected Runnable prepararCombos() { return () -> {}; }

    protected abstract List<Object[]> cargarFilas();
    protected abstract void alSeleccionar(int id);
    protected abstract void alGuardar(Integer id);
    protected abstract void alEliminar(int id);
    protected abstract void limpiarCampos();
}
