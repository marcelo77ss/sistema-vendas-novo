/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import javax.swing.JDialog;
import com.sistemavendas.dao.FuncionarioDAO;
import com.sistemavendas.model.Funcionario;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/**
 *
 * @author marce
 */
public class FuncionarioFormDialog extends JDialog {
    
        private JTextField txtNome, txtCargo, txtEmail, txtTelefone, txtUsuario, txtSenha;
    private JFormattedTextField txtSalario;
    private JCheckBox chkAtivo;
    private JButton btnSalvar, btnCancelar;
    private Funcionario funcionario;
    private boolean salvo = false;
    private FuncionariosPanel parentPanel;

    public FuncionarioFormDialog(Frame owner, FuncionariosPanel parent) {
        super(owner, "Cadastro de Funcionário", true);
        this.parentPanel = parent;
        initComponents();
        layoutComponents();
        addListeners();
        setSize(400, 450);
        setLocationRelativeTo(owner);
    }

    public FuncionarioFormDialog(Frame owner, FuncionariosPanel parent, Funcionario funcionario) {
        this(owner, parent);
        this.funcionario = funcionario;
        carregarDados();
    }

    private void initComponents() {
        txtNome = new JTextField(20);
        txtCargo = new JTextField(20);
        txtEmail = new JTextField(20);
        txtTelefone = new JTextField(20);
        txtUsuario = new JTextField(20);
        txtSenha = new JTextField(20);
        
        txtSalario = new JFormattedTextField(new BigDecimal(0));
        txtSalario.setColumns(10);
        
        chkAtivo = new JCheckBox("Ativo");
        chkAtivo.setSelected(true);
        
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

        int row = 0;

        // Nome
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Nome:*"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtNome, gbc);

        // Cargo
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Cargo:*"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtCargo, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtEmail, gbc);

        // Telefone
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtTelefone, gbc);

        // Salário
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Salário:*"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtSalario, gbc);

        // Usuário
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Usuário:*"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtUsuario, gbc);

        // Senha
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(new JLabel("Senha:*"), gbc);
        gbc.gridx = 1; gbc.gridy = row - 1;
        mainPanel.add(txtSenha, gbc);

        // Ativo
        gbc.gridx = 0; gbc.gridy = row++;
        mainPanel.add(chkAtivo, gbc);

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

    public void carregarDados() {
        if (funcionario != null) {
            txtNome.setText(funcionario.getNome());
            txtCargo.setText(funcionario.getCargo());
            txtEmail.setText(funcionario.getEmail());
            txtTelefone.setText(funcionario.getTelefone());
            txtSalario.setValue(funcionario.getSalario());
            txtUsuario.setText(funcionario.getUsuario());
            txtSenha.setText(funcionario.getSenha());
            chkAtivo.setSelected(funcionario.getAtivo());
            setTitle("Editar Funcionário");
        }
    }

    private void salvar() {
        if (!validarCampos()) return;

        try {
            FuncionarioDAO dao = new FuncionarioDAO();
            
            if (funcionario == null) {
                funcionario = new Funcionario();
            }
            
            funcionario.setNome(txtNome.getText().trim());
            funcionario.setCargo(txtCargo.getText().trim());
            funcionario.setEmail(txtEmail.getText().trim());
            funcionario.setTelefone(txtTelefone.getText().trim());
            String salarioStr = txtSalario.getText().replace(",", ".");
            funcionario.setSalario(Double.valueOf(salarioStr));
            funcionario.setUsuario(txtUsuario.getText().trim());
            funcionario.setSenha(txtSenha.getText().trim());
            funcionario.setAtivo(chkAtivo.isSelected());

            if (funcionario.getId() == null) {
                dao.salvar(funcionario);
                JOptionPane.showMessageDialog(this, "Funcionário cadastrado com sucesso!");
            } else {
                dao.atualizar(funcionario);
                JOptionPane.showMessageDialog(this, "Funcionário atualizado com sucesso!");
            }
            
            salvo = true;
            parentPanel.carregarDados();
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar funcionário: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCampos() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do funcionário!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocus();
            return false;
        }
        
        if (txtCargo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o cargo!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtCargo.requestFocus();
            return false;
        }
        
        if (txtUsuario.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o usuário!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtUsuario.requestFocus();
            return false;
        }
        
        if (txtSenha.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a senha!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtSenha.requestFocus();
            return false;
        }
        
        try {
            new BigDecimal(txtSalario.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Salário inválido!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtSalario.requestFocus();
            return false;
        }
        
        return true;
    }

    public boolean isSalvo() {
        return salvo;
    }
}
