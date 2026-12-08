/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Scripts;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author camil
 */
public class TableManagement {
    
    public static void fillTable(JTable table, ArrayList<Object[]> data) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        
        model.setRowCount(0);
        
        for (Object[] row : data) {
            model.addRow(row);
        }

        table.setModel(model);
    }
    
    public static void FillJList(JList<String> jlist, ArrayList<String> Names) {
        DefaultListModel<String> modelo = new DefaultListModel<>();
        
        // Agregar los nuevos nombres al modelo
        for (String name : Names) {
            modelo.addElement(name);
        }
        
        // Asignar el modelo actualizado al JList
        jlist.setModel(modelo);
    }
    
    public static void fillComboBox(JComboBox<String> comboBox, ArrayList<String> nameList) {
        comboBox.removeAllItems(); // Limpiar el combobox antes de llenarlo
        comboBox.addItem("");
        for (String name : nameList) {
            comboBox.addItem(name);
        }
    }
    
    public static void fillComboBoxWithAInitialElement(JComboBox<String> comboBox,
            ArrayList<String> nameList, String InitialElement) {
        comboBox.removeAllItems(); // Limpiar el combobox antes de llenarlo
        for (String name : nameList) {
            comboBox.addItem(name);               
        }
    }
    
    public static void fillComboBoxWithoutSpace(JComboBox<String> comboBox, ArrayList<String> nameList) {
        comboBox.removeAllItems(); // Limpiar el combobox antes de llenarlo
        for (String name : nameList) {
            comboBox.addItem(name);
        }
    }
    
}
