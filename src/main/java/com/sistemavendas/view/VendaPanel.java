/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.ClienteDAO;
import com.sistemavendas.dao.ProdutoDAO;
import com.sistemavendas.dao.VendaDAO;
import com.sistemavendas.model.Cliente;
import com.sistemavendas.model.ItemVenda;
import com.sistemavendas.model.Produto;
import com.sistemavendas.model.Venda;
import com.sistemavendas.model.Venda.FormaPagamento;
import com.sistemavendas.util.SessionManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author marce
 */
public class VendaPanel extends JPanel {
    
    private boolean preenchendoDados = false;
    private JTextField txtNomeCliente;
    private JTextField txtTelefoneCliente;
    private JTextField txtCpfCliente;
    private JTextField txtCodigoProduto;
    private JComboBox<FormaPagamento> cmbFormaPagamento;
    
    private JLabel lblNomeCliente;
    private JLabel lblNomeProduto;
    private JLabel lblPrecoProduto;
    private JLabel lblEstoqueProduto;
    private JLabel lblSubtotalVenda;
    
    private JSpinner spnQuantidade;
    private JTable tblItens;
    private DefaultTableModel tableModel;
    private JLabel lblTotal;
    
    private List<ItemVenda> itensVenda;
    private double totalVenda;
    
    // DAOs
    private ClienteDAO clienteDAO;
    private ProdutoDAO produtoDAO;
    private VendaDAO vendaDAO;
    
    // Botões
    private JButton btnAdicionar, btnRemoverItem, btnFinalizar, btnCancelarVenda;
    
    // Cliente e produto selecionados
    private Cliente clienteSelecionado;
    private Produto produtoSelecionado;

    public VendaPanel() {
        this.clienteDAO = new ClienteDAO();
        this.produtoDAO = new ProdutoDAO();
        this.vendaDAO = new VendaDAO();
        
        itensVenda = new ArrayList<>();
        totalVenda = 0.0;
        clienteSelecionado = null;
        produtoSelecionado = null;
        
        initComponents();
        layoutComponents();
        addListeners();
        configurarPesquisaCliente();
        carregarDados();
    }
    
    private void initComponents() {
        // Campos de pesquisa
        txtCpfCliente = new JTextField(20);
        txtCodigoProduto = new JTextField(20);
        cmbFormaPagamento = new JComboBox<>(FormaPagamento.values());
        
        // Labels de informação
        lblNomeCliente = new JLabel("Nenhum cliente selecionado");
        lblNomeCliente.setForeground(Color.GRAY);
        
        lblNomeProduto = new JLabel("Nenhum produto selecionado");
        lblNomeProduto.setForeground(Color.GRAY);
        
        lblPrecoProduto = new JLabel("Preço: R$ 0,00");
        lblPrecoProduto.setForeground(Color.BLUE);
        
        lblEstoqueProduto = new JLabel("Estoque: 0");
        lblEstoqueProduto.setForeground(Color.RED);
        
        lblSubtotalVenda = new JLabel("SUBTOTAL: R$ 0,00");
        lblSubtotalVenda.setForeground(new Color(0, 100, 0));
        lblSubtotalVenda.setFont(new Font("Arial", Font.BOLD, 18));
        lblSubtotalVenda.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Spinner de quantidade
        spnQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        
        // Tabela de itens
        String[] colunas = {"Código", "Produto", "Quantidade", "Preço Unit."};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblItens = new JTable(tableModel);
        tblItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblItens.setRowHeight(25);
        
        // Botões
        btnAdicionar = criarBotao("➕ Adicionar", new Color(40, 167, 69));
        btnRemoverItem = criarBotao("🗑️ Remover Item", new Color(255, 193, 7));
        btnFinalizar = criarBotao("💳 Finalizar Venda", new Color(0, 123, 255));
        btnCancelarVenda = criarBotao("❌ Cancelar Venda", new Color(108, 117, 125));
        
        // Labels
        lblTotal = new JLabel("R$ 0,00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 24));
        lblTotal.setForeground(new Color(0, 100, 0));
        
        // Campos extras para dados do cliente
        txtNomeCliente = new JTextField(20);
        txtNomeCliente.setEditable(false);
        txtTelefoneCliente = new JTextField(15);
        txtTelefoneCliente.setEditable(false);
    }
    
    private JButton criarBotao(String texto, Color corFundo) {
        JButton botao = new JButton(texto);
        botao.setBackground(corFundo);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        botao.setPreferredSize(new Dimension(140, 40));
        return botao;
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);
        splitPane.setDividerSize(4);
        splitPane.setResizeWeight(0.5);
        
        JPanel panelEsquerdo = criarPanelEsquerdo();
        JPanel panelDireito = criarPanelDireito();
        
        splitPane.setLeftComponent(panelEsquerdo);
        splitPane.setRightComponent(panelDireito);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel criarPanelEsquerdo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 123, 255), 2), 
            "Dados da Venda"
        ));
        
        // Seção de dados do cliente
        JPanel panelCliente = new JPanel(new GridBagLayout());
        panelCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
        panelCliente.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panelCliente.add(new JLabel("🔍 CPF ou Nome:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        txtCpfCliente.setPreferredSize(new Dimension(200, 30));
        panelCliente.add(txtCpfCliente, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panelCliente.add(lblNomeCliente, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panelCliente.add(new JLabel("Nome:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        txtNomeCliente.setPreferredSize(new Dimension(200, 25));
        panelCliente.add(txtNomeCliente, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panelCliente.add(new JLabel("Telefone:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        txtTelefoneCliente.setPreferredSize(new Dimension(150, 25));
        panelCliente.add(txtTelefoneCliente, gbc);
        
        // Forma de Pagamento
        JPanel panelPagamento = new JPanel(new GridBagLayout());
        panelPagamento.setBorder(BorderFactory.createTitledBorder("Pagamento"));
        panelPagamento.setBackground(Color.WHITE);
        
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5, 5, 5, 5);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        
        gbc2.gridx = 0; gbc2.gridy = 0;
        panelPagamento.add(new JLabel("💳 Forma de Pagamento:"), gbc2);
        
        gbc2.gridx = 1; gbc2.gridy = 0;
        cmbFormaPagamento.setPreferredSize(new Dimension(150, 30));
        panelPagamento.add(cmbFormaPagamento, gbc2);
        
        // Seção de produtos
        JPanel panelProduto = new JPanel(new GridBagLayout());
        panelProduto.setBorder(BorderFactory.createTitledBorder("Produto"));
        panelProduto.setBackground(Color.WHITE);
        
        GridBagConstraints gbc3 = new GridBagConstraints();
        gbc3.insets = new Insets(5, 5, 5, 5);
        gbc3.fill = GridBagConstraints.HORIZONTAL;
        
        gbc3.gridx = 0; gbc3.gridy = 0;
        panelProduto.add(new JLabel("🔍 Código do Produto:"), gbc3);
        
        gbc3.gridx = 1; gbc3.gridy = 0; gbc3.weightx = 1.0;
        txtCodigoProduto.setPreferredSize(new Dimension(150, 30));
        panelProduto.add(txtCodigoProduto, gbc3);
        
        gbc3.gridx = 2; gbc3.gridy = 0;
        btnAdicionar.setPreferredSize(new Dimension(120, 30));
        panelProduto.add(btnAdicionar, gbc3);
        
        gbc3.gridx = 0; gbc3.gridy = 1; gbc3.gridwidth = 3;
        panelProduto.add(lblNomeProduto, gbc3);
        
        gbc3.gridx = 0; gbc3.gridy = 2;
        panelProduto.add(lblPrecoProduto, gbc3);
        
        gbc3.gridx = 1; gbc3.gridy = 2;
        panelProduto.add(lblEstoqueProduto, gbc3);
        
        gbc3.gridx = 2; gbc3.gridy = 2;
        gbc3.insets= new Insets(5, 2, 5, 5);
        panelProduto.add(new JLabel("Quantidade:"), gbc3);
        
        gbc3.gridx = 3; gbc3.gridy = 2;
        spnQuantidade.setPreferredSize(new Dimension(80, 30));
        panelProduto.add(spnQuantidade, gbc3);
        
        // Adicionar todos os painéis
        JPanel panelDados = new JPanel(new BorderLayout(10, 10));
        panelDados.add(panelCliente, BorderLayout.NORTH);
        panelDados.add(panelPagamento, BorderLayout.CENTER);
        panelDados.add(panelProduto, BorderLayout.SOUTH);
        
        panel.add(panelDados, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel criarPanelDireito() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(40, 167, 69), 2), 
            "Itens da Venda"
        ));
        
        JPanel panelSubtotal = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelSubtotal.setBackground(new Color(240, 240, 240));
        panelSubtotal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSubtotal.add(lblSubtotalVenda);
        
        JScrollPane scrollPane = new JScrollPane(tblItens);
        scrollPane.setPreferredSize(new Dimension(500, 250));
        
        JPanel panelBotoes = new JPanel(new BorderLayout(10, 10));
        panelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelBotoes.setBackground(Color.WHITE);
        
        JPanel panelRemover = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRemover.setBackground(Color.WHITE);
        panelRemover.add(btnRemoverItem);
        
        JPanel panelAcoesFinais = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelAcoesFinais.setBackground(Color.WHITE);
        panelAcoesFinais.add(btnCancelarVenda);
        panelAcoesFinais.add(btnFinalizar);
        
        panelBotoes.add(panelRemover, BorderLayout.WEST);
        panelBotoes.add(panelAcoesFinais, BorderLayout.EAST);
        
        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTotal.setBackground(Color.WHITE);
        panelTotal.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        JLabel lblTextoTotal = new JLabel("TOTAL DA VENDA: ");
        lblTextoTotal.setFont(new Font("Arial", Font.BOLD, 14));
        panelTotal.add(lblTextoTotal);
        panelTotal.add(lblTotal);
        
        panel.add(panelSubtotal, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(panelTotal, BorderLayout.SOUTH);
        panel.add(panelBotoes, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void addListeners() {
        btnAdicionar.addActionListener(e -> adicionarItem());
        btnRemoverItem.addActionListener(e -> removerItemSelecionado());
        btnFinalizar.addActionListener(e -> finalizarVenda());
        btnCancelarVenda.addActionListener(e -> cancelarVenda());
    }

        private void configurarPesquisaCliente() {
        // Timer para evitar pesquisas muito rápidas
        Timer timer = new Timer(500, e -> {
            if(!preenchendoDados) {
                pesquisarCliente();
            }
        });
        timer.setRepeats(false);
        
            txtCpfCliente.getDocument().addDocumentListener(new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            if (!preenchendoDados) {
                timer.restart();
            }
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            if (!preenchendoDados) {
                timer.restart();
            }
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            if (!preenchendoDados) {
                timer.restart();
            }
        }
    });

        txtCpfCliente.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !preenchendoDados) {
                    timer.stop();
                    pesquisarPorCpfExato();
                }
            }
        });
        
            txtCodigoProduto.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                pesquisarProdutoPorCodigo();
            }
        }
    });

    JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spnQuantidade.getEditor();
    editor.getTextField().addActionListener(e -> adicionarItem());
}

     
    private void pesquisarCliente() {
    if (preenchendoDados) {
        return;
    }
    
    String texto = txtCpfCliente.getText().trim();
    
    if (texto.length() >= 2) {
        SwingUtilities.invokeLater(() -> {
            if (preenchendoDados) return;
            
            try {
                // ⚠️ CORREÇÃO: Extrai apenas números do texto para verificar se é CPF
                String apenasNumeros = texto.replaceAll("[^\\d]", "");
                
                // Se tem 11 dígitos (CPF completo) ou 3-10 dígitos (CPF parcial)
                if (apenasNumeros.matches("\\d{11}") || apenasNumeros.matches("\\d{3,10}")) {
                    Cliente clientePorCpf = clienteDAO.buscarAtivoPorCpf(apenasNumeros);
                    if (clientePorCpf != null) {
                        preencherDadosCliente(clientePorCpf);
                        return;
                    }
                    
                    // ⚠️ CORREÇÃO ADICIONAL: Se não encontrou por CPF exato, tenta por CPF parcial
                    List<Cliente> clientesPorCpfParcial = clienteDAO.pesquisarPorCpfParcial(apenasNumeros);
                    if (clientesPorCpfParcial.size() == 1) {
                        preencherDadosCliente(clientesPorCpfParcial.get(0));
                        return;
                    } else if (clientesPorCpfParcial.size() > 1) {
                        mostrarDialogSelecaoCliente(clientesPorCpfParcial);
                        return;
                    }
                }
                
                // Se não encontrou por CPF, busca por nome
                List<Cliente> clientesEncontrados = clienteDAO.buscarAtivosPorNome(texto);
                
                if (clientesEncontrados.size() == 1) {
                    preencherDadosCliente(clientesEncontrados.get(0));
                } else if (clientesEncontrados.size() > 1) {
                    mostrarDialogSelecaoCliente(clientesEncontrados);
                } else {
                    limparDadosCliente();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    } else if (texto.isEmpty()) {
        limparDadosCliente();
    }
}
        
    private void carregarDados() {
        limparInfoProduto();
        clienteSelecionado = null;
        lblNomeCliente.setText("Nenhum cliente selecionado");
        lblNomeCliente.setForeground(Color.GRAY);
        
        totalVenda = 0.0;
        itensVenda.clear();
        tableModel.setRowCount(0);
        atualizarTotalESubtotal();
        
        txtCpfCliente.setText("");
        txtCodigoProduto.setText("");
        spnQuantidade.setValue(1);
        cmbFormaPagamento.setSelectedIndex(0);
    }
    
    private void removerItemSelecionado() {
        int selectedRow = tblItens.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um item para remover!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja remover o item selecionado?",
            "Confirmar Remoção de Item",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            ItemVenda itemRemovido = itensVenda.get(selectedRow);
            totalVenda -= itemRemovido.getSubtotal();
            
            itensVenda.remove(selectedRow);
            tableModel.removeRow(selectedRow);
            
            atualizarTotalESubtotal();
        }
    }
    
    private void atualizarTotalESubtotal() {
        double subtotal = 0.0;
        for (ItemVenda item : itensVenda) {
            subtotal += item.getSubtotal();
        }
        
        lblSubtotalVenda.setText(String.format("SUBTOTAL: R$ %.2f", subtotal));
        lblTotal.setText(String.format("R$ %.2f", totalVenda));
    }
    
    private void adicionarItem() {
        if (produtoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Pesquise e selecione um produto primeiro!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            txtCodigoProduto.requestFocus();
            return;
        }
        
        int quantidade = (Integer) spnQuantidade.getValue();
        
        if (quantidade <= 0) {
            JOptionPane.showMessageDialog(this, "Quantidade deve ser maior que zero!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (quantidade > produtoSelecionado.getEstoque()) {
            JOptionPane.showMessageDialog(this, 
                "Estoque insuficiente!\nDisponível: " + produtoSelecionado.getEstoque() + " unidades", 
                "Estoque Insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        for (ItemVenda item : itensVenda) {
            if (item.getProduto().getId().equals(produtoSelecionado.getId())) {
                JOptionPane.showMessageDialog(this, 
                    "Este produto já foi adicionado à venda!", 
                    "Produto Duplicado", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        
        double preco = produtoSelecionado.getPreco().doubleValue();
        ItemVenda novoItem = new ItemVenda(produtoSelecionado, quantidade, preco);
        itensVenda.add(novoItem);
        
        tableModel.addRow(new Object[]{
            produtoSelecionado.getCodigo(),
            produtoSelecionado.getNome(), 
            quantidade, 
            String.format("R$ %.2f", preco)
        });
        
        totalVenda += novoItem.getSubtotal();
        atualizarTotalESubtotal();
        
        limparInfoProduto();
        txtCodigoProduto.setText("");
        spnQuantidade.setValue(1);
        txtCodigoProduto.requestFocus();
    }
    
    private boolean validarClienteAntesVenda() {
        if (clienteSelecionado == null) {
            JOptionPane.showMessageDialog(this, 
                "Nenhum cliente selecionado!", 
                "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            Cliente clienteAtualizado = clienteDAO.buscarAtivoPorCpf(clienteSelecionado.getCpf());
            if (clienteAtualizado == null) {
                JOptionPane.showMessageDialog(this, 
                    "❌ Cliente '" + clienteSelecionado.getNome() + "' está INATIVO!\n" +
                    "Não é possível finalizar a venda para este cliente.", 
                    "Cliente Inativo", JOptionPane.ERROR_MESSAGE);
                
                clienteSelecionado = null;
                limparDadosCliente();
                txtCpfCliente.requestFocus();
                return false;
            }
            
            clienteSelecionado = clienteAtualizado;
            return true;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao validar cliente: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private void finalizarVenda() {
        
    // Verificação mais detalhada do cliente
    if (clienteSelecionado == null) {
        JOptionPane.showMessageDialog(this, 
            "❌ Nenhum cliente selecionado!\n\n" +
            "Pesquise e selecione um cliente primeiro usando:\n" +
            "• CPF completo\n" + 
            "• Parte do nome (2+ caracteres)\n" +
            "• Enter para confirmar seleção", 
            "Cliente Não Selecionado", 
            JOptionPane.WARNING_MESSAGE);
        txtCpfCliente.requestFocus();
        return;
    }
        
        if (!validarClienteAntesVenda()) {
            return;
        }
        
        FormaPagamento formaPagamento = (FormaPagamento) cmbFormaPagamento.getSelectedItem();
        
        if (formaPagamento == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma forma de pagamento!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (itensVenda.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione itens à venda!", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String mensagemConfirmacao = String.format(
                "Deseja finalizar a venda?\n\n" +
                "👤 Cliente: %s\n" +
                "💳 Pagamento: %s\n" +
                "📦 Itens: %d\n" +
                "💰 Subtotal: R$ %.2f\n" +
                "💵 Total: R$ %.2f",
                clienteSelecionado.getNome(),
                formatarFormaPagamento(formaPagamento),
                itensVenda.size(),
                totalVenda,
                totalVenda
            );
            
            int confirm = JOptionPane.showConfirmDialog(this,
                mensagemConfirmacao,
                "Confirmar Finalização",
                JOptionPane.YES_NO_OPTION);
                
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            
            Venda venda = new Venda();
            venda.setCliente(clienteSelecionado);
            venda.setFuncionario(SessionManager.getInstance().getFuncionarioLogado());
            venda.setDataVenda(LocalDateTime.now());
            venda.setTotal(BigDecimal.valueOf(totalVenda));
            venda.setFormaPagamento(formaPagamento);
            
            for (ItemVenda item : itensVenda) {
                venda.adicionarItem(item);
            }
            
            vendaDAO.salvar(venda);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String mensagemSucesso = String.format(
                "✅ Venda finalizada com sucesso!\n\n" +
                "📋 Número: %d\n" +
                "📅 Data: %s\n" +
                "👤 Cliente: %s\n" +
                "👨‍💼 Vendedor: %s\n" +
                "💳 Pagamento: %s\n" +
                "📦 Total de itens: %d\n" +
                "💰 Valor total: R$ %.2f",
                venda.getId(),
                venda.getDataVenda().format(formatter),
                clienteSelecionado.getNome(),
                venda.getFuncionario().getNome(),
                formatarFormaPagamento(formaPagamento),
                itensVenda.size(),
                totalVenda
            );
            
            JOptionPane.showMessageDialog(this, 
                mensagemSucesso,
                "Venda Concluída", 
                JOptionPane.INFORMATION_MESSAGE);
            
            limparVenda();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Erro ao finalizar venda: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void cancelarVenda() {
        if (itensVenda.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há itens para limpar!", 
                "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Deseja cancelar toda a venda?\nTodos os itens serão removidos.",
            "Confirmar Cancelamento da Venda",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            limparVenda();
            JOptionPane.showMessageDialog(this, 
                "Venda cancelada com sucesso!", 
                "Venda Cancelada", JOptionPane.INFORMATION_MESSAGE);
            
        }
    }
    
    private void limparVenda() {
        itensVenda.clear();
        tableModel.setRowCount(0);
        totalVenda = 0.0;
        atualizarTotalESubtotal();
        clienteSelecionado = null;
        txtCpfCliente.setText("");
        lblNomeCliente.setText("Nenhum cliente selecionado");
        lblNomeCliente.setForeground(Color.GRAY);
        cmbFormaPagamento.setSelectedIndex(0);
        limparInfoProduto();
        txtCodigoProduto.setText("");
        spnQuantidade.setValue(1);
    }
    
    private void limparInfoProduto() {
        produtoSelecionado = null;
        lblNomeProduto.setText("Nenhum produto selecionado");
        lblNomeProduto.setForeground(Color.GRAY);
        lblPrecoProduto.setText("Preço: R$ 0,00");
        lblEstoqueProduto.setText("Estoque: 0");
        lblEstoqueProduto.setForeground(Color.RED);
    }
 
     private void pesquisarPorCpfExato() {
        if (preenchendoDados) return; // Não pesquisa se estiver preenchendo
        
        String cpf = txtCpfCliente.getText().trim();
        if (!cpf.isEmpty()) {
            try {
                // Remove formatação do CPF se houver
                cpf = cpf.replaceAll("[^\\d]", "");
                
                Cliente cliente = clienteDAO.buscarAtivoPorCpf(cpf);
                if (cliente != null) {
                    preencherDadosCliente(cliente);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Nenhum cliente ativo encontrado com este CPF!", 
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erro ao buscar cliente: " + ex.getMessage(), 
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    
    
    private void verificarClienteSelecionado() {
    if (clienteSelecionado != null) {
        System.out.println("Cliente atual selecionado: " + clienteSelecionado.getNome());
    } else {
        System.out.println("Nenhum cliente selecionado no momento");
    }
}

        private void mostrarDialogSelecaoCliente(List<Cliente> clientes) {
        if (preenchendoDados) return; // Não mostra diálogo se estiver preenchendo
        
        String[] opcoes = new String[clientes.size()];
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            opcoes[i] = c.getNome() + " - " + formatarCpf(c.getCpf());
        }
        
        String selecionado = (String) JOptionPane.showInputDialog(
            this,
            "Selecione o cliente:",
            "Múltiplos clientes encontrados",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcoes,
            opcoes[0]
        );
        
        if (selecionado != null && !preenchendoDados) {
            // Extrai o CPF da seleção
            String cpfSelecionado = selecionado.split(" - ")[1].replaceAll("[^\\d]", "");
            
            // Encontra o cliente correspondente
            Cliente clienteSelecionado = clientes.stream()
                .filter(c -> c.getCpf().equals(cpfSelecionado))
                .findFirst()
                .orElse(null);
            
            if (clienteSelecionado != null) {
                preencherDadosCliente(clienteSelecionado);
            }
        }
    }
    
            private void preencherDadosCliente(Cliente cliente) {
        if (cliente == null) return;
        
        preenchendoDados = true; // Bloqueia novas pesquisas
        
        clienteSelecionado = cliente;
        txtCpfCliente.setText(cliente.getCpf());
        txtNomeCliente.setText(cliente.getNome());
        txtTelefoneCliente.setText(cliente.getTelefone() != null ? cliente.getTelefone() : "");
        lblNomeCliente.setText("✅ " + cliente.getNome());
        lblNomeCliente.setForeground(new Color(0, 100, 0));
        
        System.out.println("Cliente selecionado para venda: " + cliente.getNome() + " - CPF: " + cliente.getCpf());
        
        // Libera após um pequeno delay para garantir que tudo foi processado
        SwingUtilities.invokeLater(() -> {
            preenchendoDados = false;
        });
    }
    
    
    private void limparDadosCliente() {
    preenchendoDados = true; // Bloqueia durante a limpeza
    
    clienteSelecionado = null;
    txtNomeCliente.setText("");
    txtTelefoneCliente.setText("");
    lblNomeCliente.setText("Nenhum cliente selecionado");
    lblNomeCliente.setForeground(Color.GRAY);
    
    SwingUtilities.invokeLater(() -> {
        preenchendoDados = false;
    });
}

    private void pesquisarProdutoPorCodigo() {
        String codigo = txtCodigoProduto.getText().trim();
        
        if (codigo.isEmpty()) {
            limparInfoProduto();
            return;
        }
        
        try {
            Produto produto = produtoDAO.pesquisarPorCodigo(codigo);
            if (produto != null) {
                produtoSelecionado = produto;
                lblNomeProduto.setText("✅ " + produto.getNome());
                lblNomeProduto.setForeground(new Color(0, 100, 0));
                lblPrecoProduto.setText("Preço: R$ " + String.format("%.2f", produto.getPreco()));
                lblEstoqueProduto.setText("Estoque: " + produto.getEstoque());
                lblEstoqueProduto.setForeground(produto.getEstoque() > 10 ? Color.BLUE : Color.ORANGE);
                
                // Foca no spinner para facilitar a adição
                spnQuantidade.requestFocus();
            } else {
                limparInfoProduto();
                lblNomeProduto.setText("❌ Produto não encontrado");
                lblNomeProduto.setForeground(Color.RED);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao pesquisar produto: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatarFormaPagamento(FormaPagamento formaPagamento) {
        if (formaPagamento == null) {
            return "Não informado";
        }

        switch (formaPagamento) {
            case DINHEIRO:
                return "💵 Dinheiro";
            case CARTAO_CREDITO:
                return "💳 Cartão de Crédito";
            case CARTAO_DEBITO:
                return "💳 Cartão de Débito";
            case PIX:
                return "📱 PIX";
            default:
                return formaPagamento.toString();
        }
    }

    private String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }
}