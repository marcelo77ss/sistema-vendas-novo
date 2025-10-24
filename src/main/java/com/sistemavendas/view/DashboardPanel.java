/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.ClienteDAO;
import com.sistemavendas.dao.ProdutoDAO;
import com.sistemavendas.dao.VendaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author marce
 */
public class DashboardPanel extends JPanel {
    
        private JLabel lblTotalVendas, lblProdutosEstoque, lblClientes, lblVendasHoje;
    
    // DAOs
    private VendaDAO vendaDAO;
    private ProdutoDAO produtoDAO;
    private ClienteDAO clienteDAO;
    
    // Labels dos valores (agora armazenamos diretamente as labels)
    private JLabel lblValorTotalVendas, lblValorProdutosEstoque, lblValorClientes, lblValorVendasHoje;
    
    public DashboardPanel() {
        this.vendaDAO = new VendaDAO();
        this.produtoDAO = new ProdutoDAO();
        this.clienteDAO = new ClienteDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);
        
        initComponents();
        layoutComponents();
        carregarDados();
    }
    
    private void initComponents() {
        // Inicializar as labels dos valores
        lblValorTotalVendas = criarLabelValor("Carregando...", new Color(0, 123, 255));
        lblValorProdutosEstoque = criarLabelValor("Carregando...", new Color(40, 167, 69));
        lblValorClientes = criarLabelValor("Carregando...", new Color(255, 193, 7));
        lblValorVendasHoje = criarLabelValor("Carregando...", new Color(220, 53, 69));
    }
    
    private JLabel criarLabelValor(String valor, Color cor) {
        JLabel lblValor = new JLabel(valor, JLabel.CENTER);
        lblValor.setFont(new Font("Arial", Font.BOLD, 24));
        lblValor.setForeground(cor);
        return lblValor;
    }
    
    private JPanel criarCard(String titulo, JLabel lblValor, Color cor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cor, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(200, 120));
        
        JLabel lblTitulo = new JLabel(titulo, JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitulo.setForeground(Color.DARK_GRAY);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        
        return card;
    }
    
    private void layoutComponents() {
        // Painel de cards
        JPanel panelCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panelCards.setBackground(Color.WHITE);
        
        // Criar cards com as labels já referenciadas
        panelCards.add(criarCard("Total de Vendas", lblValorTotalVendas, new Color(0, 123, 255)));
        panelCards.add(criarCard("Produtos em Estoque", lblValorProdutosEstoque, new Color(40, 167, 69)));
        panelCards.add(criarCard("Clientes Cadastrados", lblValorClientes, new Color(255, 193, 7)));
        panelCards.add(criarCard("Vendas Hoje", lblValorVendasHoje, new Color(220, 53, 69)));
        
        // Título
        JLabel lblTitulo = new JLabel("📊 DASHBOARD - VISÃO GERAL", JLabel.CENTER);
        lblTitulo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        lblTitulo.setForeground(new Color(0, 123, 255));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Painel principal
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.add(lblTitulo, BorderLayout.NORTH);
        mainPanel.add(panelCards, BorderLayout.CENTER);
        
        // Botão atualizar
        JButton btnAtualizar = new JButton("🔄 Atualizar Dados");
        btnAtualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarDados();
            }
        });
        
        JPanel panelSouth = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSouth.setBackground(Color.WHITE);
        panelSouth.add(btnAtualizar);
        
        mainPanel.add(panelSouth, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void carregarDados() {
        try {
            // Buscar dados reais do banco
            double totalVendas = vendaDAO.calcularTotalVendas();
            int totalProdutos = produtoDAO.calcularTotalEstoque();
            int totalClientes = clienteDAO.contarTotal();
            int vendasHoje = vendaDAO.contarVendasHoje();
            
            // Atualizar labels diretamente - MUITO MAIS SIMPLES!
            lblValorTotalVendas.setText(String.format("R$ %.2f", totalVendas));
            lblValorProdutosEstoque.setText(String.valueOf(totalProdutos));
            lblValorClientes.setText(String.valueOf(totalClientes));
            lblValorVendasHoje.setText(String.valueOf(vendasHoje));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar dados do dashboard: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}