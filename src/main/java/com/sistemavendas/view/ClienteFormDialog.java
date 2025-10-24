/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import javax.swing.JDialog;
import com.sistemavendas.dao.ClienteDAO;
import com.sistemavendas.model.Cliente;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author marce
 */
public class ClienteFormDialog extends JDialog {
    
    private JTextField txtNome, txtCpf, txtEmail, txtTelefone, txtEndereco;
    private JButton btnSalvar, btnCancelar;
    private Cliente cliente;
    private boolean salvo = false;
    private ClientesPanel parentPanel;
    private VendaPanel vendaPanel;

    public ClienteFormDialog(Frame owner, ClientesPanel parent) {
        super(owner, "Cadastro de Cliente", true);
        this.parentPanel = parent;
        this.vendaPanel = vendaPanel;
        initComponents();
        layoutComponents();
        addListeners();
        setSize(400, 350);
        setLocationRelativeTo(owner);
    }
    
        // CONSTRUTOR 2: Para editar cliente (com VendaPanel)
    public ClienteFormDialog(Frame owner, ClientesPanel parent, Cliente cliente, VendaPanel vendaPanel) {
        this(owner, parent, vendaPanel);
        this.cliente = cliente;
        carregarDados();
    }

    // CONSTRUTOR 4: Para editar cliente (sem VendaPanel - para compatibilidade)
    public ClienteFormDialog(Frame owner, ClientesPanel parent, Cliente cliente) {
        this(owner, parent, cliente, null); // Chama o construtor principal com vendaPanel null
    }

    
    
    public ClienteFormDialog(Frame owner, ClientesPanel parent, VendaPanel vendaPanel) {
        this(owner, parent);
        this.cliente = cliente;
        carregarDados();
    }

    private void initComponents() {
        txtNome = new JTextField(20);
        txtCpf = new JTextField(20);
        txtEmail = new JTextField(20);
        txtTelefone = new JTextField(20);
        txtEndereco = new JTextField(20);
        
        btnSalvar = new JButton("💾 Salvar");
        btnCancelar = new JButton("❌ Cancelar");
        
        btnSalvar.setBackground(new Color(40, 167, 69));
        btnSalvar.setForeground(Color.WHITE);
        btnCancelar.setBackground(new Color(220, 53, 69));
        btnCancelar.setForeground(Color.WHITE);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Nome
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Nome:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        mainPanel.add(txtNome, gbc);

        // CPF
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("CPF:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        mainPanel.add(txtCpf, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        mainPanel.add(txtEmail, gbc);

        // Telefone
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        mainPanel.add(txtTelefone, gbc);

        // Endereço
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Endereço:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        mainPanel.add(txtEndereco, gbc);

        // Botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotoes.add(btnCancelar);
        panelBotoes.add(btnSalvar);

        add(mainPanel, BorderLayout.CENTER);
        add(panelBotoes, BorderLayout.SOUTH);
    }

    private void addListeners() {
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void carregarDados() {
        if (cliente != null) {
            txtNome.setText(cliente.getNome());
            txtCpf.setText(cliente.getCpf());
            txtEmail.setText(cliente.getEmail());
            txtTelefone.setText(cliente.getTelefone());
            txtEndereco.setText(cliente.getEndereco());
            setTitle("Editar Cliente");
        }
    }

     private void salvar() {
        if (!validarCampos()) return;

        try {
            ClienteDAO dao = new ClienteDAO();
            
            if (cliente == null) {
                cliente = new Cliente();
            }
            
            cliente.setNome(txtNome.getText().trim());
            cliente.setCpf(txtCpf.getText().trim());
            cliente.setEmail(txtEmail.getText().trim());
            cliente.setTelefone(txtTelefone.getText().trim());
            cliente.setEndereco(txtEndereco.getText().trim());

            if (cliente.getId() == null) {
                dao.salvar(cliente);
                JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso!");
            } else {
                dao.atualizar(cliente);
                JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso!");
            }
            
            salvo = true;
            
            // Atualizar ClientesPanel
            if (parentPanel != null) {
                parentPanel.carregarDados();
            }
            
            // Atualizar VendaPanel se existir
            if (vendaPanel != null) {
                
            }
            
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar cliente: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCampos() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do cliente!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocus();
            return false;
        }
        
        if (txtCpf.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o CPF!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtCpf.requestFocus();
            return false;
        }
        
        return true;
    }

    public boolean isSalvo() {
        return salvo;
    }
    
    
}
