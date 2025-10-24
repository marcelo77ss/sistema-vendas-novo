/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;
// Classe para autocomplete em JComboBox
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.List;

/**
 *
 * @author marce
 */  
public class AutoCompleteComboBox extends JComboBox<String> {
    private List<String> allItems;
    private boolean selecting = false;

    public AutoCompleteComboBox(List<String> items) {
        super(items.toArray(new String[0]));
        this.allItems = items;
        
        JTextField textField = (JTextField) getEditor().getEditorComponent();
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateList();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateList();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateList();
            }
        });
        
        setEditable(true);
    }

    private void updateList() {
        if (selecting) return;
        
        JTextField textField = (JTextField) getEditor().getEditorComponent();
        String text = textField.getText().toLowerCase();
        
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        
        for (String item : allItems) {
            if (item.toLowerCase().contains(text)) {
                model.addElement(item);
            }
        }
        
        setModel(model);
        setSelectedItem(text);
        textField.setCaretPosition(text.length());
        showPopup();
    }
}

