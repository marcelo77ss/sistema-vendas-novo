/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.ProdutoDAO;
import com.sistemavendas.model.Produto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import java.awt.Frame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/**
 *
 * @author marce
 */
public class ProdutoFormDialog extends JDialog{
    
    private JTextField txtCodigo;
    private JTextField txtNome;
    private JTextField txtCategoria;
    private JTextField txtDescricao;
    private JTextField txtPreco;
    private JSpinner spnEstoque;
    private JButton btnSalvar;
    private JButton btnCancelar;
    
    private Produto produto;
    private boolean salvo = false;
    private ProdutosPanel parentPanel;

    public ProdutoFormDialog(Frame parent, ProdutosPanel parentPanel, Produto produto) {
        super(parent, "Produto", true);
        this.parentPanel = parentPanel;
        this.produto = produto;
        
        initComponents();
        layoutComponents();
        addListeners();
        carregarDadosProduto();
        
        setSize(500, 400);
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        txtCodigo = new JTextField(20);
        txtNome = new JTextField(20);
        txtCategoria = new JTextField(20);
        txtDescricao = new JTextField(20);
        txtPreco = new JTextField(20);
        
        // Spinner para estoque com valores de 0 a 1000
        spnEstoque = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        
        // Estilização dos botões
        btnSalvar.setBackground(new Color(40, 167, 69));
        btnSalvar.setForeground(Color.WHITE);
        btnCancelar.setBackground(new Color(220, 53, 69));
        btnCancelar.setForeground(Color.WHITE);
    }
    
    private void layoutComponents() {
        // Usar um painel principal com border
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Painel de formulário
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Dados do Produto"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Código
        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Código:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        panelForm.add(txtCodigo, gbc);
        
        // Nome
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Nome:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        panelForm.add(txtNome, gbc);
        
        // Categoria
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Categoria:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        panelForm.add(txtCategoria, gbc);
        
        // Descrição
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        panelForm.add(txtDescricao, gbc);
        
        // Preço
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Preço:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        panelForm.add(txtPreco, gbc);
        
        // Estoque
        gbc.gridx = 0; gbc.gridy = 5;
        panelForm.add(new JLabel("Estoque:*"), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        panelForm.add(spnEstoque, gbc);
        
        // Painel de botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnCancelar);
        
        // Adicionar ao painel principal
        mainPanel.add(panelForm, BorderLayout.CENTER);
        mainPanel.add(panelBotoes, BorderLayout.SOUTH);
        
        // Adicionar o painel principal ao dialog
        add(mainPanel);
    }
    
    private void addListeners() {
        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        
        // Enter no campo preço salva
        txtPreco.addActionListener(e -> salvar());
        
        // Foco automático no código se for novo produto
        if (produto == null) {
            SwingUtilities.invokeLater(() -> txtCodigo.requestFocus());
        }
    }
    
    private void carregarDadosProduto() {
        if (produto != null) {
            txtCodigo.setText(produto.getCodigo() != null ? produto.getCodigo() : "");
            txtNome.setText(produto.getNome() != null ? produto.getNome() : "");
            txtCategoria.setText(produto.getCategoria() != null ? produto.getCategoria() : "");
            txtDescricao.setText(produto.getDescricao() != null ? produto.getDescricao() : "");
            txtPreco.setText(produto.getPreco() != null ? String.format("%.2f", produto.getPreco()) : "0.00");
            spnEstoque.setValue(produto.getEstoque() != null ? produto.getEstoque() : 0);
            
            // Tornar código não editável quando editar
            txtCodigo.setEditable(false);
            setTitle("Editar Produto - " + produto.getCodigo());
        } else {
            setTitle("Novo Produto");
        }
    }
    
    private void salvar() {
        if (!validarCampos()) return;

        try {
            ProdutoDAO dao = new ProdutoDAO();
            
            if (produto == null) {
                produto = new Produto();
            }
            
            // DEFINIR O CÓDIGO (campo obrigatório)
            produto.setCodigo(txtCodigo.getText().trim());
            produto.setNome(txtNome.getText().trim());
            produto.setCategoria(txtCategoria.getText().trim());
            produto.setDescricao(txtDescricao.getText().trim());
            
            // Converter o valor do formatted field para BigDecimal
            String precoStr = txtPreco.getText().replace(",", ".");
            produto.setPreco(new BigDecimal(precoStr));
            
            produto.setEstoque((Integer) spnEstoque.getValue());

            if (produto.getId() == null) {
                dao.salvar(produto);
                JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!");
            } else {
                dao.atualizar(produto);
                JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");
            }
            
            salvo = true;
            if (parentPanel != null) {
                parentPanel.carregarDados();
            }
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao salvar produto: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private boolean validarCampos() {
        // Validar código
        if (txtCodigo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o código do produto!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtCodigo.requestFocus();
            return false;
        }
        
        // Validar nome
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do produto!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtNome.requestFocus();
            return false;
        }
        
        // Validar categoria
        if (txtCategoria.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a categoria!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtCategoria.requestFocus();
            return false;
        }
        
        // Validar preço
        try {
            String precoStr = txtPreco.getText().replace(",", ".");
            BigDecimal preco = new BigDecimal(precoStr);
            if (preco.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Preço deve ser maior que zero!", "Aviso", JOptionPane.WARNING_MESSAGE);
                txtPreco.requestFocus();
                return false;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Preço inválido!", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtPreco.requestFocus();
            return false;
        }
        
        // Validar se código já existe (apenas para novo produto)
        if (produto == null || produto.getId() == null) {
            try {
                ProdutoDAO dao = new ProdutoDAO();
                Produto produtoExistente = dao.pesquisarPorCodigo(txtCodigo.getText().trim());
                if (produtoExistente != null) {
                    JOptionPane.showMessageDialog(this, 
                        "Código já existe!\nProduto: " + produtoExistente.getNome(), 
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                    txtCodigo.requestFocus();
                    return false;
                }
            } catch (Exception e) {
                // Ignora erro na verificação, permite salvar
            }
        }
        
        return true;
    }

    public boolean isSalvo() {
        return salvo;
    }
}