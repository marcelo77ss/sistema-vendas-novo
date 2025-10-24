
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.FuncionarioDAO;
import com.sistemavendas.model.Funcionario;
import com.sistemavendas.util.SessionManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author marce
 */
public class LoginScreen extends JFrame{
        
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnLogin;
    private JButton btnSair;
    
    // DECLARE o funcionarioDAO como variável de instância
    private FuncionarioDAO funcionarioDAO;
    
    public LoginScreen() {
        // INICIALIZE o DAO no construtor
        this.funcionarioDAO = new FuncionarioDAO();
        
        setTitle("Sistema de Vendas - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 330);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
        layoutComponents();
        addListeners();
    }
    
    private void initComponents() {
        txtUsuario = new JTextField(20);
        txtSenha = new JPasswordField(20);
        btnLogin = new JButton("🚪 Entrar");
        btnSair = new JButton("❌ Sair");
        
        // Estilização
        btnLogin.setBackground(new Color(40, 167, 69));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(120, 35));
        
        btnSair.setBackground(new Color(220, 53, 69));
        btnSair.setForeground(Color.WHITE);
        btnSair.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        btnSair.setFocusPainted(false);
        btnSair.setPreferredSize(new Dimension(120, 35));
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Painel principal
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Título
        JLabel lblTitle = new JLabel("🚀 SISTEMA DE VENDAS", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 27));
        lblTitle.setForeground(new Color(0, 123, 255));
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);
        
        // Subtítulo
        JLabel lblSubtitle = new JLabel("🔐 Faça login para continuar", JLabel.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lblSubtitle.setForeground(new Color(108, 117, 125));
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.insets = new Insets(5, 10, 20, 10);
        mainPanel.add(lblSubtitle, gbc);
        
        // Usuário
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblUsuario = new JLabel("👤 Usuário:");
        lblUsuario.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        mainPanel.add(lblUsuario, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        txtUsuario.setPreferredSize(new Dimension(200, 30));
        mainPanel.add(txtUsuario, gbc);
        
        // Senha
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblSenha = new JLabel("🔒 Senha:");
        lblSenha.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        mainPanel.add(lblSenha, gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        txtSenha.setPreferredSize(new Dimension(200, 30));
        mainPanel.add(txtSenha, gbc);
        
        // Painel de botões
        JPanel panelBotoes = new JPanel(new GridBagLayout());
        panelBotoes.setBackground(Color.WHITE);
        GridBagConstraints gbcBotoes = new GridBagConstraints();
        gbcBotoes.insets = new Insets(10, 10, 10, 10);
        
        // Botão Entrar
        gbcBotoes.gridx = 0; gbcBotoes.gridy = 0;
        panelBotoes.add(btnLogin, gbcBotoes);
        
        // Botão Sair
        gbcBotoes.gridx = 1; gbcBotoes.gridy = 0;
        panelBotoes.add(btnSair, gbcBotoes);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        mainPanel.add(panelBotoes, gbc);
        
        // Informações
        JLabel lblInfo = new JLabel("⏎ Enter para entrar | ESC para sair", JLabel.CENTER);
        lblInfo.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 12));
        lblInfo.setForeground(new Color(108, 117, 125));
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 0, 10);
        mainPanel.add(lblInfo, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void addListeners() {
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarLogin();
            }
        });
        
        btnSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sair();
            }
        });
        
        // Enter para login
        txtSenha.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarLogin();
            }
        });
        
        // ESC para sair
        getRootPane().registerKeyboardAction(
            new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    sair();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Foco automático no campo usuário
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                txtUsuario.requestFocusInWindow();
            }
        });
    }
    
    private void realizarLogin() {
        String usuario = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword());
        
        if (usuario.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ Preencha todos os campos!", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            txtUsuario.requestFocus();
            return;
        }
        
        try {
            // Mostrar feedback visual
            btnLogin.setText("⏳ Entrando...");
            btnLogin.setEnabled(false);
            btnSair.setEnabled(false);
            
            // AGORA funcionarioDAO está declarado e inicializado!
            Funcionario funcionario = funcionarioDAO.autenticar(usuario, senha);
            
            if (funcionario != null) {
                // Configurar sessão
                SessionManager.getInstance().setFuncionarioLogado(funcionario);
                
                // Feedback de sucesso
                btnLogin.setText("✅ Sucesso!");
                
                // Abrir tela principal com pequeno delay
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Thread.sleep(500); // Pequeno delay para ver o feedback
                            new MainScreen().setVisible(true);
                            dispose(); // Fecha a tela de login
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }
                });
            } else {
                // Restaurar botão
                btnLogin.setText("🚪 Entrar");
                btnLogin.setEnabled(true);
                btnSair.setEnabled(true);
                
                JOptionPane.showMessageDialog(this, 
                    "❌ Usuário ou senha inválidos!", 
                    "Erro de Login", 
                    JOptionPane.ERROR_MESSAGE);
                txtSenha.setText("");
                txtSenha.requestFocus();
            }
        } catch (Exception e) {
            // Restaurar botão
            btnLogin.setText("🚪 Entrar");
            btnLogin.setEnabled(true);
            btnSair.setEnabled(true);
            
            JOptionPane.showMessageDialog(this, 
                "💥 Erro ao conectar com o banco de dados: " + e.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void sair() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "🚪 Deseja realmente sair do sistema?",
            "Confirmar Saída",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
}