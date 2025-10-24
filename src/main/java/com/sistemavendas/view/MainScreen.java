/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/**
 *
 * @author marce
 */
public class MainScreen extends JFrame {

    private JTabbedPane tabbedPane;
    private JMenuBar menuBar;
    private VendaPanel vendaPanel;
    
    public MainScreen() {
        setTitle("Sistema de Vendas - Principal");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // Adicionar listener para confirmar saída
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSaida();
            }
        });
        
        initComponents();
        criarMenu();
        vendaPanel = new VendaPanel();
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        try {
            
            VendaPanel vendaPanel = new VendaPanel();
            ClientesPanel clientesPanel = new ClientesPanel(vendaPanel);
            
            // Abas do sistema
            tabbedPane.addTab("🏠 Dashboard", new DashboardPanel());
            tabbedPane.addTab("🛒 Nova Venda", new VendaPanel());
            tabbedPane.addTab("📦 Produtos", new ProdutosPanel());
            tabbedPane.addTab("👥 Clientes", new ClientesPanel());
            tabbedPane.addTab("👨‍💼 Funcionários", new FuncionariosPanel()); // NOVA ABA
            tabbedPane.addTab("📊 Relatórios", new RelatoriosPanel());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erro ao carregar algumas abas: " + e.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
        
        add(tabbedPane);
    }
    
    private void criarMenu() {
        menuBar = new JMenuBar();
        
        // Menu Arquivo
        JMenu menuArquivo = new JMenu("Arquivo");
        
        // Item Sair
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.setIcon(new ImageIcon("src/main/resources/icons/exit.png")); // Opcional: ícone
        itemSair.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        itemSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmarSaida();
            }
        });
        
        menuArquivo.add(itemSair);
        
        // Menu Ajuda
        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem itemSobre = new JMenuItem("Sobre");
        itemSobre.addActionListener(e -> mostrarSobre());
        menuAjuda.add(itemSobre);
        
        // Adicionar menus à barra
        menuBar.add(menuArquivo);
        menuBar.add(menuAjuda);
        
        setJMenuBar(menuBar);
    }
    
    private void confirmarSaida() {
        int option = JOptionPane.showConfirmDialog(this,
            "Deseja realmente sair do sistema?",
            "Confirmar Saída",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (option == JOptionPane.YES_OPTION) {
            // Fechar conexões se necessário
            try {
                // SessionManager.getInstance().logout(); // Se tiver gerenciador de sessão
                System.exit(0);
            } catch (Exception e) {
                System.exit(0);
            }
        }
    }
    
    private void mostrarSobre() {
        JOptionPane.showMessageDialog(this,
            "Sistema de Vendas\n" +
            "Versão 1.0\n" +
            "Desenvolvido por Marcelo\n" +
            "© 2025 - Todos os direitos reservados",
            "Sobre o Sistema",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new MainScreen().setVisible(true);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                        "Erro ao iniciar tela principal: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
        });
    }
}