package co.edu.uniajc.academico.vista;
import co.edu.uniajc.academico.dao.implementacion.HistorialCalificacionDAO;
import co.edu.uniajc.academico.modelo.Usuario;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
public class PanelHistorialCalificaciones extends JPanel {
    private final Usuario usuario;
    private final JButton actualizar = Estilo.boton("Actualizar");
    private final JLabel estado = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Estudiante", "Materia", "Docente", "Semestre", "Periodo", "Nota anterior", "Nota nueva", "Fecha", "Tipo", "Registrado por", "ID matrícula"},0) {
        @Override public boolean isCellEditable(int f,int c) { return false; }
    };
    public PanelHistorialCalificaciones(Usuario usuario, co.edu.uniajc.academico.controlador.ControladorMatricula controlador) {
        super(new BorderLayout(8,12)); this.usuario=usuario;
        JTextField buscar = new JTextField();
        JPanel cabecera = new JPanel(new BorderLayout(8,0));
        cabecera.add(new JLabel("Buscar:"), BorderLayout.WEST); cabecera.add(buscar, BorderLayout.CENTER); JPanel acciones = new JPanel(); JButton editar = Estilo.boton("Editar nota actual"); acciones.add(editar); acciones.add(actualizar); cabecera.add(acciones, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);
        JTable tabla = new JTable(modelo); tabla.setRowHeight(32); tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos={180,150,180,75,85,100,100,200,180,220};
        for(int i=0;i<anchos.length;i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        tabla.removeColumn(tabla.getColumnModel().getColumn(10));
        tabla.getColumnModel().getColumn(5).setCellRenderer(new ColorCalificacion());
        tabla.getColumnModel().getColumn(6).setCellRenderer(new ColorCalificacion());
        editar.addActionListener(e -> {
            int fila=tabla.getSelectedRow(); if(fila<0){JOptionPane.showMessageDialog(this,"Seleccione un registro.");return;}
            int id=((Number)modelo.getValueAt(tabla.convertRowIndexToModel(fila),10)).intValue();
            String nota=JOptionPane.showInputDialog(this,"Nueva nota actual (0.0 - 5.0). Se conservará el historial:");
            if(nota==null || nota.isBlank()) return;
            editar.setEnabled(false);
            new SwingWorker<Void,Void>(){
                protected Void doInBackground(){controlador.calificar(id,nota,usuario);return null;}
                protected void done(){try{get();activar();}catch(Exception ex){JOptionPane.showMessageDialog(PanelHistorialCalificaciones.this,ex.getCause()==null?ex.getMessage():ex.getCause().getMessage());}finally{editar.setEnabled(true);}}
            }.execute();
        });
        TableRowSorter<DefaultTableModel> filtro = new TableRowSorter<>(modelo); tabla.setRowSorter(filtro);
        buscar.getDocument().addDocumentListener(new DocumentListener(){
            private void filtrar(){ filtro.setRowFilter(RowFilter.regexFilter("(?i)"+Pattern.quote(buscar.getText()))); }
            public void insertUpdate(DocumentEvent e){filtrar();} public void removeUpdate(DocumentEvent e){filtrar();} public void changedUpdate(DocumentEvent e){filtrar();}
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER); add(estado, BorderLayout.SOUTH);
        actualizar.addActionListener(e -> activar());
    }
    public void activar(){
        if(!actualizar.isEnabled()) return; actualizar.setEnabled(false); estado.setText("Cargando historial...");
        new SwingWorker<List<Object[]>,Void>(){
            protected List<Object[]> doInBackground(){return new HistorialCalificacionDAO().listar(usuario);}
            protected void done(){try{var filas=get(); modelo.setRowCount(0); for(var fila:filas) modelo.addRow(fila); estado.setText(filas.size()+" registros de calificaciones");}
            catch(Exception e){modelo.setRowCount(0); estado.setText("No se pudo cargar el historial. Verifique la migración SQL y la conexión.");} finally{actualizar.setEnabled(true);}}
        }.execute();
    }
}
