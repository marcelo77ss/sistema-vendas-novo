/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.ClienteDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import com.sistemavendas.model.Cliente;
import java.util.List;

/**
 *
 * @author marce
 */
public class ClientesPanel extends JPanel {
    
    private JTable tblClientes;
    private DefaultTableModel tableModel;
    private JButton btnNovo, btnEditar, btnExcluir, btnAtualizar;
    private ClienteDAO clienteDAO; // Nome correto da variável
    private List<Cliente> clientes; // Nome correto da lista
    private VendaPanel vendaPanel;
    
    
    public ClientesPanel(VendaPanel vendaPanel) {
        this.vendaPanel = vendaPanel;
        this.clienteDAO = new ClienteDAO();
    }
    public ClientesPanel() {
        this.clienteDAO = new ClienteDAO(); // Inicializar o DAO
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        layoutComponents();
        addListeners();
        carregarDados(); // Chamar para carregar os dados
    }
    
    private void initComponents() {
        // Tabela de clientes - COLUNAS CORRETAS
        String[] colunas = {"ID", "Nome", "CPF", "Telefone", "Email", "Status" };
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblClientes = new JTable(tableModel);
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Botões
        btnNovo = new JButton("➕ Novo Cliente");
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
        JScrollPane scrollPane = new JScrollPane(tblClientes);
        
        add(panelBotoes, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void addListeners() {
        btnNovo.addActionListener(e -> novoCliente());
        btnEditar.addActionListener(e -> editarCliente());
        btnExcluir.addActionListener(e -> excluirCliente());
        btnAtualizar.addActionListener(e -> carregarDados());
    }
    
    // MÉTODO CORRIGIDO
    public void carregarDados() {
            try {
        // ⚠️ CORREÇÃO: Usar listarAtivos() em vez de listarTodos()
        List<Cliente> clientes = clienteDAO.listarAtivos(); // ← MUDANÇA AQUI
        tableModel.setRowCount(0);
        
        for (Cliente cliente : clientes) {
            tableModel.addRow(new Object[]{
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getAtivo()? "Ativo" : "Inativo"
            });
        }
        
        
        System.out.println("✅ Clientes ATIVOS carregados: " + clientes.size());
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao carregar clientes: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
    
    // Método auxiliar para formatar data
    private String formatarData(Object data) {
        if (data == null) return "N/A";
        return data.toString(); // Ou formate como preferir
    }
    
        private void novoCliente() {
        try {
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame parentFrame = null;
            
            if (parentWindow instanceof Frame) {
                parentFrame = (Frame) parentWindow;
            }
            
            // Passar a referência do VendaPanel
            ClienteFormDialog dialog = new ClienteFormDialog(parentFrame, this, vendaPanel);
            dialog.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao abrir formulário de cliente: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
        private void editarCliente() {
    int selectedRow = tblClientes.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Selecione um cliente para editar!", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        // Obter o ID do cliente
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        System.out.println("ID do cliente selecionado: " + idObj);
        
        Long clienteId = null;
        
        if (idObj instanceof Long) {
            clienteId = (Long) idObj;
        } else if (idObj instanceof Integer) {
            clienteId = ((Integer) idObj).longValue();
        } else if (idObj instanceof String) {
            try {
                clienteId = Long.parseLong((String) idObj);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID inválido: " + idObj, "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        if (clienteId == null) {
            JOptionPane.showMessageDialog(this, "Não foi possível obter o ID do cliente!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Buscar cliente no banco
        Cliente cliente = clienteDAO.buscarPorId(clienteId);
        
        if (cliente != null) {
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame parentFrame = null;
            
            if (parentWindow instanceof Frame) {
                parentFrame = (Frame) parentWindow;
            }
            
            // Usar o construtor correto (sem VendaPanel para simplificar)
            ClienteFormDialog dialog = new ClienteFormDialog(parentFrame, this, cliente);
            dialog.setVisible(true);
            
        } else {
            JOptionPane.showMessageDialog(this, "Cliente não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, 
            "Erro ao editar cliente: " + e.getMessage(), 
            "Erro", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

    private void excluirCliente() {
        int selectedRow = tblClientes.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para excluir!",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long clienteId = (Long) tableModel.getValueAt(selectedRow, 0);
        String clienteNome = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja EXCLUIR LOGICAMENTE o cliente?\n\n"
                + "ID: " + clienteId + "\n"
                + "Nome: " + clienteNome + "\n\n"
                + "⚠️  O cliente será marcado como INATIVO e não aparecerá nas pesquisas,\n"
                + "mas o histórico de vendas será mantido.",
                "Confirmar Exclusão Lógica",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Exclusão lógica
                clienteDAO.excluir(clienteId);

                // Remove da tabela visual
                tableModel.removeRow(selectedRow);

                JOptionPane.showMessageDialog(this,
                        "✅ Cliente excluído logicamente com sucesso!\n\n"
                        + "O cliente '" + clienteNome + "' foi marcado como INATIVO.\n"
                        + "Não aparecerá mais nas pesquisas de venda,\n"
                        + "mas o histórico permanece intacto.",
                        "Exclusão Lógica Concluída",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "❌ Erro ao excluir cliente: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
} 