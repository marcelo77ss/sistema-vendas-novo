package com.sistemavendas;

import com.sistemavendas.view.LoginScreen;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args ){
        
        System.out.println("🚀 INICIANDO SISTEMA DE VENDAS...");
        
        // Iniciar diretamente a interface
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new LoginScreen().setVisible(true);
                    System.out.println("✅ Sistema iniciado com sucesso!");
                } catch (Exception e) {
                    System.err.println("❌ Erro: " + e.getMessage());
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, 
                        "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}