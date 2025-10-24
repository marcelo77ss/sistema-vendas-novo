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
import java.awt.Frame;
import java.awt.Window;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author marce
 */
public class ProdutosPanel extends JPanel{

    private JTable tblProdutos;
    private DefaultTableModel tableModel;
    private JButton btnNovo, btnEditar, btnExcluir, btnAtualizar;
    
    private ProdutoDAO produtoDAO;
    private List<Produto> produtos;
    
    public ProdutosPanel() {
        this.produtoDAO = new ProdutoDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        layoutComponents();
        addListeners();
        carregarDados();
    }
    
    private void initComponents() {
        // Tabela de produtos
        String[] colunas = {"ID", "Código", "Nome", "Categoria", "Preço", "Estoque", "Descrição"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProdutos = new JTable(tableModel);
        tblProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Botões
        btnNovo = new JButton("➕ Novo Produto");
        btnEditar = new JButton("✏️ Editar");
        btnExcluir = new JButton("🗑️ Excluir");
        btnAtualizar = new JButton("🔄 Atualizar");
        
        // Estilização
        btnNovo.setBackground(new Color(40, 167, 69));
        btnNovo.setForeground(Color.WHITE);
        btnEditar.setBackground(new Color(255, 193, 7));
        btnExcluir.setBackground(new Color(220, 53, 69));
        btnExcluir.setForeground(Color.WHITE);
        btnAtualizar.setBackground(new Color(0, 123, 255));
        btnAtualizar.setForeground(Color.WHITE);
    }
    
    private void layoutComponents() {
        // Painel de botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotoes.add(btnNovo);
        panelBotoes.add(btnEditar);
        panelBotoes.add(btnExcluir);
        panelBotoes.add(btnAtualizar);
        
        // Tabela
        JScrollPane scrollPane = new JScrollPane(tblProdutos);
        
        add(panelBotoes, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void addListeners() {
        btnNovo.addActionListener(e -> novoProduto());
        btnEditar.addActionListener(e -> editarProduto());
        btnExcluir.addActionListener(e -> excluirProduto());
        btnAtualizar.addActionListener(e -> carregarDados());
    }
    
    public void carregarDados() {
    try {
        // Limpar tabela
        tableModel.setRowCount(0);
        
        // Buscar produtos do banco
        produtos = produtoDAO.listarTodos();
        
        // DEBUG: Mostrar dados que serão adicionados
        System.out.println("=== DADOS QUE SERÃO ADICIONADOS NA TABELA ===");
        for (Produto produto : produtos) {
            System.out.println("ID: " + produto.getId() + 
                ", Código: " + produto.getCodigo() + 
                ", Nome: " + produto.getNome() + 
                ", Categoria: " + produto.getCategoria() + 
                ", Preço: " + produto.getPreco() + 
                ", Estoque: " + produto.getEstoque() + 
                ", Descrição: " + produto.getDescricao());
        }
        
        // Popular tabela
        for (Produto produto : produtos) {
            tableModel.addRow(new Object[]{
                produto.getId(),           // Coluna 0 - ID
                produto.getCodigo(),       // Coluna 1 - Código  
                produto.getNome(),         // Coluna 2 - Nome
                produto.getCategoria(),    // Coluna 3 - Categoria
                String.format("R$ %.2f", produto.getPreco()), // Coluna 4 - Preço
                produto.getEstoque(),      // Coluna 5 - Estoque
                produto.getDescricao()     // Coluna 6 - Descrição
            });
        }
        
        System.out.println("Produtos carregados: " + produtos.size());
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao carregar produtos: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
     
           // Método auxiliar para formatar data
private String formatarData(LocalDateTime data) {
    if (data == null) {
        return "Data não disponível";
    }
    try {
        java.time.format.DateTimeFormatter formatter = 
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return data.format(formatter);
    } catch (Exception e) {
        return data.toString();
    }
}
    
        private void novoProduto() {
        try {
            // Obter a janela pai de forma segura
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame parentFrame = null;
            
            if (parentWindow instanceof Frame) {
                parentFrame = (Frame) parentWindow;
            }
            
            // Criar o dialog para novo produto
            ProdutoFormDialog dialog = new ProdutoFormDialog(parentFrame, this, null);
            dialog.setVisible(true);
            
            // Recarregar dados se o produto foi salvo
            if (dialog.isSalvo()) {
                carregarDados();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao abrir formulário de produto: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void editarProduto() {
    int selectedRow = tblProdutos.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Selecione um produto para editar!", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        // Obter o ID do produto da tabela
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        System.out.println("ID do produto selecionado: " + idObj + " (Tipo: " + (idObj != null ? idObj.getClass().getSimpleName() : "null") + ")");
        
        Long produtoId = null;
        
        if (idObj instanceof Long) {
            produtoId = (Long) idObj;
        } else if (idObj instanceof Integer) {
            produtoId = ((Integer) idObj).longValue();
        } else if (idObj instanceof String) {
            try {
                produtoId = Long.parseLong((String) idObj);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID inválido: " + idObj, "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        if (produtoId == null) {
            JOptionPane.showMessageDialog(this, "Não foi possível obter o ID do produto!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        System.out.println("Buscando produto com ID: " + produtoId);
        
        // Buscar produto no banco
        Produto produto = produtoDAO.buscarPorId(produtoId);
        
        if (produto != null) {
            System.out.println("Produto encontrado: " + produto.getNome());
            
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame parentFrame = null;
            
            if (parentWindow instanceof Frame) {
                parentFrame = (Frame) parentWindow;
            }
            
            // Abrir dialog de edição
            ProdutoFormDialog dialog = new ProdutoFormDialog(parentFrame, this, produto);
            dialog.setVisible(true);
            
        } else {
            JOptionPane.showMessageDialog(this, "Produto não encontrado no banco de dados!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao editar produto: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
    
    private void excluirProduto() {
        int selectedRow = tblProdutos.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para excluir!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long produtoId = (Long) tableModel.getValueAt(selectedRow, 0);
        String produtoNome = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Tem certeza que deseja excluir o produto?\n" + 
            "ID: " + produtoId + "\n" +
            "Nome: " + produtoNome, 
            "Confirmar Exclusão", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                produtoDAO.excluir(produtoId);
                tableModel.removeRow(selectedRow);
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao excluir produto: " + e.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}