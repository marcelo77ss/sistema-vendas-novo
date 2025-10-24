/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.FuncionarioDAO;
import com.sistemavendas.model.Funcionario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Window;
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
public class FuncionariosPanel extends JPanel{
    
    private JTable tblFuncionarios;
    private DefaultTableModel tableModel;
    private JButton btnNovo, btnEditar, btnExcluir, btnAtualizar;
    private FuncionarioDAO funcionarioDAO;
    private List<Funcionario> funcionarios;

    public FuncionariosPanel() {
        this.funcionarioDAO = new FuncionarioDAO();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        layoutComponents();
        addListeners();
        carregarDados();
    }
    
    private void initComponents() {
        // Tabela de funcionários
        String[] colunas = {"ID", "Nome", "Cargo", "Email", "Telefone", "Usuário", "Status"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblFuncionarios = new JTable(tableModel);
        tblFuncionarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Botões
        btnNovo = new JButton("➕ Novo Funcionário");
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
        JScrollPane scrollPane = new JScrollPane(tblFuncionarios);
        
        add(panelBotoes, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void addListeners() {
        btnNovo.addActionListener(e -> novoFuncionario());
        btnEditar.addActionListener(e -> editarFuncionario());
        btnExcluir.addActionListener(e -> excluirFuncionario());
        btnAtualizar.addActionListener(e -> carregarDados());
    }
    
    public void carregarDados() {
        try {
            // Limpar tabela
            tableModel.setRowCount(0);
            
            // Buscar funcionários do banco
            funcionarios = funcionarioDAO.listarAtivos();
            
            // Popular tabela
            for (Funcionario funcionario : funcionarios) {
                tableModel.addRow(new Object[]{
                    funcionario.getId(),
                    funcionario.getNome(),
                    funcionario.getCargo(),
                    funcionario.getEmail(),
                    funcionario.getTelefone(),
                    funcionario.getUsuario(),
                    funcionario.getAtivo()? "Ativo" : "Inativo"
                });
            }
            
            System.out.println("✅ Funcionários ATIVOS carregados: " + funcionarios.size());
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao carregar funcionários: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
     private void novoFuncionario() {
    try {
        // Obter o JFrame pai
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        Frame parentFrame = null;
        
        if (parentWindow instanceof Frame) {
            parentFrame = (Frame) parentWindow;
        }
        
        FuncionarioFormDialog dialog = new FuncionarioFormDialog(parentFrame, this);
        dialog.setVisible(true); // Este método já existe em JDialog
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao abrir formulário: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
    
     private void editarFuncionario() {
    int selectedRow = tblFuncionarios.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Selecione um funcionário para editar!", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        // Obter o ID do funcionário
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        System.out.println("ID do funcionário selecionado: " + idObj);
        
        Long funcionarioId = null;
        
        if (idObj instanceof Long) {
            funcionarioId = (Long) idObj;
        } else if (idObj instanceof Integer) {
            funcionarioId = ((Integer) idObj).longValue();
        } else if (idObj instanceof String) {
            try {
                funcionarioId = Long.parseLong((String) idObj);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID inválido: " + idObj, "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        if (funcionarioId == null) {
            JOptionPane.showMessageDialog(this, "Não foi possível obter o ID do funcionário!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Buscar funcionário no banco
        Funcionario funcionario = funcionarioDAO.buscarPorId(funcionarioId);
        
        if (funcionario != null) {
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame parentFrame = null;
            
            if (parentWindow instanceof Frame) {
                parentFrame = (Frame) parentWindow;
            }
            
            FuncionarioFormDialog dialog = new FuncionarioFormDialog(parentFrame, this, funcionario);
            dialog.setVisible(true);
            
        } else {
            JOptionPane.showMessageDialog(this, "Funcionário não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao editar funcionário: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}
    
     private void excluirFuncionario() {
    int selectedRow = tblFuncionarios.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Selecione um funcionário para excluir!", 
            "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    Long funcionarioId = (Long) tableModel.getValueAt(selectedRow, 0);
    String funcionarioNome = (String) tableModel.getValueAt(selectedRow, 1);
    
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Tem certeza que deseja EXCLUIR LOGICAMENTE o funcionário?\n\n" + 
        "ID: " + funcionarioId + "\n" +
        "Nome: " + funcionarioNome + "\n\n" +
        "⚠️  O funcionário será marcado como INATIVO e não aparecerá nas listagens,\n" +
        "mas o histórico de vendas será mantido.", 
        "Confirmar Exclusão Lógica", 
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);
    
    if (confirm == JOptionPane.YES_OPTION) {
        try {
            // Exclusão lógica
            funcionarioDAO.excluir(funcionarioId);
            
            // Remove da tabela visual
            tableModel.removeRow(selectedRow);
            
            JOptionPane.showMessageDialog(this, 
                "✅ Funcionário excluído logicamente com sucesso!\n\n" +
                "O funcionário '" + funcionarioNome + "' foi marcado como INATIVO.\n" +
                "Não aparecerá mais nas listagens,\n" +
                "mas o histórico de vendas permanece intacto.",
                "Exclusão Lógica Concluída", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Erro ao excluir funcionário: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
}

