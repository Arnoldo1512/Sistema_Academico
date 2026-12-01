package co.edu.uniajc.academico.vista;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
public class ColorCalificacion extends DefaultTableCellRenderer {
 public ColorCalificacion(){setHorizontalAlignment(CENTER);}
 @Override public Component getTableCellRendererComponent(JTable t,Object valor,boolean seleccionado,boolean foco,int fila,int columna){
 super.getTableCellRendererComponent(t,valor,seleccionado,foco,fila,columna);
 if(valor instanceof Number n){ double x=n.doubleValue(); setText(String.format("%.2f",x)); setBackground(x<3?new Color(254,226,226):x<4?new Color(254,243,199):new Color(220,252,231)); setForeground(x<3?new Color(153,27,27):x<4?new Color(146,64,14):new Color(22,101,52)); }
 else {setBackground(seleccionado?t.getSelectionBackground():t.getBackground());setForeground(seleccionado?t.getSelectionForeground():t.getForeground());}
 return this;
 }
}