/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.view;

import com.sistemavendas.dao.RelatorioDAO;
import com.sistemavendas.util.HibernateUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 */
public class RelatoriosPanel extends JPanel {
    
    private JComboBox<String> cmbTipoRelatorio;
    private JButton btnGerar, btnExportar;
    private JTextArea txtRelatorio;
    private JTextField txtDataInicio, txtDataFim;
    private JTextField txtMes, txtAno;
    
    private RelatorioDAO relatorioDAO;
    private DecimalFormat decimalFormat;
    
    public RelatoriosPanel() {
        this.relatorioDAO = new RelatorioDAO();
        this.decimalFormat = new DecimalFormat("R$ #,##0.00");
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        layoutComponents();
        addListeners();
    }
    
    private void initComponents() {
        // Combobox de tipos de relatório
        cmbTipoRelatorio = new JComboBox<>(new String[]{
            "Vendas por Período",
            "Produtos Mais Vendidos", 
            "Clientes que Mais Compram",
            "Estoque Crítico",
            "Faturamento Mensal",
            "Vendedores que Mais Vendem"    
        });
        
        // Campos de data
        txtDataInicio = new JTextField(10);
        txtDataFim = new JTextField(10);
        txtMes = new JTextField(2);
        txtAno = new JTextField(4);
        
        // Definir valores padrão
        LocalDate hoje = LocalDate.now();
        txtDataInicio.setText(hoje.minusDays(30).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtDataFim.setText(hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtMes.setText(String.valueOf(hoje.getMonthValue()));
        txtAno.setText(String.valueOf(hoje.getYear()));
        
        // Botões
        btnGerar = new JButton("📈 Gerar Relatório");
        btnExportar = new JButton("💾 Exportar PDF");
        
        // Área de texto para o relatório
        txtRelatorio = new JTextArea(20, 50);
        txtRelatorio.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtRelatorio.setEditable(false);
        
        // Estilização
        btnGerar.setBackground(new Color(0, 123, 255));
        btnGerar.setForeground(Color.WHITE);
        btnExportar.setBackground(new Color(108, 117, 125));
        btnExportar.setForeground(Color.WHITE);
    }
    
    private void layoutComponents() {
        // Painel superior - controles
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelControles.add(new JLabel("Tipo de Relatório:"));
        panelControles.add(cmbTipoRelatorio);
        panelControles.add(btnGerar);
        panelControles.add(btnExportar);
        
        // Painel de filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        
        // Filtros para Vendas por Período
        panelFiltros.add(new JLabel("Data Início:"));
        panelFiltros.add(txtDataInicio);
        panelFiltros.add(new JLabel("Data Fim:"));
        panelFiltros.add(txtDataFim);
        
            // Filtros para Faturamento Mensal e Vendedores
    panelFiltros.add(new JLabel("Mês:"));
        panelFiltros.add(txtMes);
        panelFiltros.add(new JLabel("Ano:"));
        panelFiltros.add(txtAno);
  
        // Filtros para Faturamento Mensal
        panelFiltros.add(new JLabel("Mês:"));
        panelFiltros.add(txtMes);
        panelFiltros.add(new JLabel("Ano:"));
        panelFiltros.add(txtAno);
        
        // Área do relatório
        JScrollPane scrollPane = new JScrollPane(txtRelatorio);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Relatório"));
        
        // Painel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.add(panelControles, BorderLayout.NORTH);
        panelPrincipal.add(panelFiltros, BorderLayout.CENTER);
        
        add(panelPrincipal, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void addListeners() {
        btnGerar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gerarRelatorio();
            }
        });
        
        btnExportar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportarRelatorio();
            }
        });
    }
    
    private void gerarRelatorio() {
        String tipoRelatorio = (String) cmbTipoRelatorio.getSelectedItem();
        StringBuilder relatorio = new StringBuilder();
        
        try {
            relatorio.append("============================================\n");
            relatorio.append("          SISTEMA DE VENDAS - RELATÓRIO     \n");
            relatorio.append("============================================\n");
            relatorio.append("Tipo: ").append(tipoRelatorio).append("\n");
            relatorio.append("Data: ").append(LocalDate.now()).append("\n");
            relatorio.append("============================================\n\n");

            switch (tipoRelatorio) {
                case "Vendas por Período":
                    gerarRelatorioVendasPeriodo(relatorio);
                    break;

                case "Produtos Mais Vendidos":
                    gerarRelatorioProdutosMaisVendidos(relatorio);
                    break;

                case "Clientes que Mais Compram":
                    gerarRelatorioClientesMaisCompram(relatorio);
                    break;

                case "Estoque Crítico":
                    gerarRelatorioEstoqueCritico(relatorio);
                    break;

                case "Faturamento Mensal":
                    gerarRelatorioFaturamentoMensal(relatorio);
                    break;

                case "Vendedores que Mais Vendem": // NOVO CASE
                    gerarRelatorioVendedoresMaisVendem(relatorio);
                    break;
            }
            
            relatorio.append("\n============================================\n");
            relatorio.append("           RELATÓRIO GERADO COM SUCESSO     \n");
            relatorio.append("============================================\n");
            
            txtRelatorio.setText(relatorio.toString());
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao gerar relatório: " + e.getMessage(), 
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void gerarRelatorioVendasPeriodo(StringBuilder relatorio) {
        try {
            LocalDate dataInicio = LocalDate.parse(txtDataInicio.getText(), 
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            LocalDate dataFim = LocalDate.parse(txtDataFim.getText(), 
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            
            List<Object[]> vendas = relatorioDAO.getVendasPorPeriodo(dataInicio, dataFim);
            BigDecimal totalPeriodo = relatorioDAO.getTotalVendasPeriodo(dataInicio, dataFim);
            
            relatorio.append("PERÍODO: ").append(txtDataInicio.getText())
                    .append(" a ").append(txtDataFim.getText()).append("\n\n");
            
            if (vendas.isEmpty()) {
                relatorio.append("Nenhuma venda encontrada no período.\n");
                return;
            }
            
            relatorio.append(String.format("%-6s %-12s %-12s %-20s %-15s\n", 
                "ID", "DATA", "VALOR", "CLIENTE", "VENDEDOR"));
            relatorio.append("----------------------------------------------------------------\n");
            
            for (Object[] venda : vendas) {
                Long id = (Long) venda[0];
                LocalDateTime data = (LocalDateTime) venda[1];
                BigDecimal total = (BigDecimal) venda[2];
                String cliente = (String) venda[3];
                String vendedor = (String) venda[4];
                
                relatorio.append(String.format("%-6d %-12s %-12s %-20s %-15s\n",
                    id,
                    data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    decimalFormat.format(total),
                    cliente.length() > 18 ? cliente.substring(0, 18) + "..." : cliente,
                    vendedor.length() > 13 ? vendedor.substring(0, 13) + "..." : vendedor
                ));
            }
            
            relatorio.append("\nTOTAL DO PERÍODO: ").append(decimalFormat.format(totalPeriodo != null ? totalPeriodo : BigDecimal.ZERO));
            relatorio.append("\nQUANTIDADE DE VENDAS: ").append(vendas.size());
            
        } catch (Exception e) {
            relatorio.append("Erro ao processar datas. Use formato DD/MM/AAAA\n");
        }
    }
    
    private void gerarRelatorioProdutosMaisVendidos(StringBuilder relatorio) {
    try {
        List<Object[]> produtos = relatorioDAO.getProdutosMaisVendidos();
        
        relatorio.append("PRODUTOS MAIS VENDIDOS\n\n");
        
        if (produtos.isEmpty()) {
            relatorio.append("Nenhum produto vendido encontrado.\n");
            return;
        }
        
        relatorio.append(String.format("%-3s %-20s %-10s %-8s %-12s\n", 
            "#", "PRODUTO", "CÓDIGO", "QTD", "TOTAL"));
        relatorio.append("----------------------------------------------------------\n");
        
        int posicao = 1;
        for (Object[] produto : produtos) {
            String nome = (String) produto[0];
            String codigo = (String) produto[1];
            Long quantidade = ((Number) produto[2]).longValue(); // CORREÇÃO: Conversão segura
            BigDecimal total = produto[3] != null ? 
                (produto[3] instanceof BigDecimal ? (BigDecimal) produto[3] : 
                 new BigDecimal(produto[3].toString())) : BigDecimal.ZERO;
            
            relatorio.append(String.format("%-3d %-20s %-10s %-8d %-12s\n",
                posicao++,
                nome != null && nome.length() > 18 ? nome.substring(0, 18) + "..." : nome,
                codigo != null ? codigo : "N/A",
                quantidade,
                decimalFormat.format(total)
            ));
        }
    } catch (Exception e) {
        relatorio.append("Erro ao gerar relatório de produtos: ").append(e.getMessage()).append("\n");
        e.printStackTrace();
    }
}
    
    private void gerarRelatorioVendedoresMaisVendem(StringBuilder relatorio) {
    try {
        int mes = Integer.parseInt(txtMes.getText());
        int ano = Integer.parseInt(txtAno.getText());
        
        // Validação dos parâmetros
        if (mes < 1 || mes > 12) {
            relatorio.append("❌ Mês deve estar entre 1 e 12.\n");
            return;
        }
        if (ano < 2000 || ano > 2100) {
            relatorio.append("❌ Ano deve estar entre 2000 e 2100.\n");
            return;
        }
        
        List<Object[]> vendedores = relatorioDAO.getVendedoresMaisVendem(mes, ano);
        
        relatorio.append("VENDEDORES QUE MAIS VENDEM - ").append(mes).append("/").append(ano).append("\n\n");
        
        if (vendedores.isEmpty()) {
            relatorio.append("ℹ️  Nenhuma venda encontrada para ").append(mes).append("/").append(ano).append("\n");
            return;
        }
        
        relatorio.append(String.format("%-3s %-20s %-15s %-8s %-12s\n", 
            "#", "VENDEDOR", "CARGO", "VENDAS", "TOTAL"));
        relatorio.append("------------------------------------------------------------\n");
        
        int posicao = 1;
        BigDecimal totalGeral = BigDecimal.ZERO;
        int totalVendas = 0;
        
        for (Object[] vendedor : vendedores) {
            String nome = vendedor[0] != null ? vendedor[0].toString() : "N/A";
            String cargo = vendedor[1] != null ? vendedor[1].toString() : "N/A";
            Long quantidadeVendas = vendedor[2] != null ? ((Number) vendedor[2]).longValue() : 0L;
            BigDecimal totalVendedor = vendedor[3] != null ? 
                (vendedor[3] instanceof BigDecimal ? (BigDecimal) vendedor[3] : 
                 new BigDecimal(vendedor[3].toString())) : BigDecimal.ZERO;
            
            // Só mostra vendedores que tiveram vendas
            if (quantidadeVendas > 0) {
                relatorio.append(String.format("%-3d %-20s %-15s %-8d %-12s\n",
                    posicao++,
                    nome.length() > 18 ? nome.substring(0, 18) + "..." : nome,
                    cargo.length() > 13 ? cargo.substring(0, 13) + "..." : cargo,
                    quantidadeVendas,
                    decimalFormat.format(totalVendedor)
                ));
                
                totalVendas += quantidadeVendas;
                totalGeral = totalGeral.add(totalVendedor);
            }
        }
        
        // Se nenhum vendedor teve vendas
        if (posicao == 1) {
            relatorio.append("ℹ️  Nenhum vendedor realizou vendas em ").append(mes).append("/").append(ano).append("\n");
            return;
        }
        
        relatorio.append("\n📊 RESUMO:\n");
        relatorio.append("• Total faturado: ").append(decimalFormat.format(totalGeral)).append("\n");
        relatorio.append("• Total de vendas: ").append(totalVendas).append("\n");
        relatorio.append("• Vendedores ativos: ").append(posicao - 1).append("\n");
        
        if (totalVendas > 0) {
            relatorio.append("• Média por venda: ").append(decimalFormat.format(
                totalGeral.divide(BigDecimal.valueOf(totalVendas), 2, BigDecimal.ROUND_HALF_UP)
            )).append("\n");
            
            // Calcula desempenho do top vendedor
            if (vendedores.size() > 0) {
                Object[] topVendedor = vendedores.get(0);
                BigDecimal totalTop = topVendedor[3] != null ? 
                    (topVendedor[3] instanceof BigDecimal ? (BigDecimal) topVendedor[3] : 
                     new BigDecimal(topVendedor[3].toString())) : BigDecimal.ZERO;
                
                if (totalGeral.compareTo(BigDecimal.ZERO) > 0) {
                    double percentual = totalTop.divide(totalGeral, 4, BigDecimal.ROUND_HALF_UP)
                                              .multiply(BigDecimal.valueOf(100))
                                              .doubleValue();
                    relatorio.append("• Top vendedor: ").append(String.format("%.1f%%", percentual)).append(" do total\n");
                }
            }
        }
        
    } catch (NumberFormatException e) {
        relatorio.append("❌ Erro: Mês e Ano devem ser números válidos.\n");
    } catch (Exception e) {
        relatorio.append("❌ Erro ao gerar relatório: ").append(e.getMessage()).append("\n");
        e.printStackTrace();
    }
}
    
    private void gerarRelatorioClientesMaisCompram(StringBuilder relatorio) {
        List<Object[]> clientes = relatorioDAO.getClientesQueMaisCompram();
        
        relatorio.append("CLIENTES QUE MAIS COMPRAM\n\n");
        
        if (clientes.isEmpty()) {
            relatorio.append("Nenhum cliente com compras encontrado.\n");
            return;
        }
        
        relatorio.append(String.format("%-3s %-20s %-15s %-8s %-12s\n", 
            "#", "CLIENTE", "CPF", "COMPRAS", "TOTAL"));
        relatorio.append("------------------------------------------------------------\n");
        
        int posicao = 1;
        for (Object[] cliente : clientes) {
            String nome = (String) cliente[0];
            String cpf = (String) cliente[1];
            Long compras = (Long) cliente[2];
            BigDecimal total = (BigDecimal) cliente[3];
            
            relatorio.append(String.format("%-3d %-20s %-15s %-8d %-12s\n",
                posicao++,
                nome.length() > 18 ? nome.substring(0, 18) + "..." : nome,
                cpf,
                compras,
                decimalFormat.format(total != null ? total : BigDecimal.ZERO)
            ));
        }
    }
    
    private void gerarRelatorioEstoqueCritico(StringBuilder relatorio) {
    try {
        List<Object[]> produtos = relatorioDAO.getEstoqueCritico();
        
        relatorio.append("ESTOQUE CRÍTICO\n\n");
        
        if (produtos.isEmpty()) {
            relatorio.append("Nenhum produto com estoque crítico.\n");
            return;
        }
        
        relatorio.append(String.format("%-20s %-10s %-8s %-12s\n", 
            "PRODUTO", "CÓDIGO", "ESTOQUE", "MÍNIMO"));
        relatorio.append("------------------------------------------------\n");
        
        for (Object[] produto : produtos) {
            String nome = (String) produto[0];
            String codigo = (String) produto[1];
            Integer estoque = (Integer) produto[2];
            Integer estoqueMinimo = (Integer) produto[3];
            
            relatorio.append(String.format("%-20s %-10s %-8d %-12d\n",
                nome != null && nome.length() > 18 ? nome.substring(0, 18) + "..." : nome,
                codigo != null ? codigo : "N/A",
                estoque != null ? estoque : 0,
                estoqueMinimo != null ? estoqueMinimo : 0
            ));
        }
    } catch (Exception e) {
        relatorio.append("Erro ao gerar relatório de estoque: ").append(e.getMessage()).append("\n");
        e.printStackTrace();
    }
}
    
    private void gerarRelatorioFaturamentoMensal(StringBuilder relatorio) {
    try {
        int mes = Integer.parseInt(txtMes.getText());
        int ano = Integer.parseInt(txtAno.getText());
        
        List<Object[]> faturamento = relatorioDAO.getFaturamentoMensal(mes, ano);
        
        relatorio.append("FATURAMENTO MENSAL - ").append(mes).append("/").append(ano).append("\n\n");
        
        if (faturamento.isEmpty()) {
            // Tenta método alternativo
            faturamento = relatorioDAO.getFaturamentoMensalAlternativo(mes, ano);
            if (faturamento.isEmpty()) {
                relatorio.append("Nenhuma venda encontrada para o período.\n");
                return;
            }
            relatorio.append("(Relatório usando método alternativo)\n\n");
        }
        
        relatorio.append(String.format("%-12s %-10s %-12s\n", 
            "DATA", "VENDAS", "FATURAMENTO"));
        relatorio.append("------------------------------------\n");
        
        BigDecimal totalMes = BigDecimal.ZERO;
        int totalVendas = 0;
        
        for (Object[] dia : faturamento) {
            String dataStr;
            Long vendas;
            BigDecimal faturamentoDia;
            
            // Verifica se é o formato agrupado ou lista simples
            if (dia.length >= 3) {
                // Formato agrupado: [data, count, sum]
                dataStr = dia[0] != null ? dia[0].toString() : "N/A";
                vendas = ((Number) dia[1]).longValue();
                faturamentoDia = dia[2] != null ? 
                    (dia[2] instanceof BigDecimal ? (BigDecimal) dia[2] : 
                     new BigDecimal(dia[2].toString())) : BigDecimal.ZERO;
            } else {
                // Formato lista: [data, total] - agrupa manualmente
                dataStr = dia[0] != null ? ((LocalDateTime) dia[0]).toLocalDate().toString() : "N/A";
                vendas = 1L;
                faturamentoDia = dia[1] != null ? 
                    (dia[1] instanceof BigDecimal ? (BigDecimal) dia[1] : 
                     new BigDecimal(dia[1].toString())) : BigDecimal.ZERO;
            }
            
            relatorio.append(String.format("%-12s %-10d %-12s\n",
                dataStr.length() > 10 ? dataStr.substring(0, 10) : dataStr,
                vendas,
                decimalFormat.format(faturamentoDia)
            ));
            
            totalVendas += vendas;
            totalMes = totalMes.add(faturamentoDia);
        }
        
        relatorio.append("\nTOTAL DO MÊS: ").append(decimalFormat.format(totalMes));
        relatorio.append("\nTOTAL DE VENDAS: ").append(totalVendas);
        if (totalVendas > 0) {
            relatorio.append("\nMÉDIA DIÁRIA: ").append(decimalFormat.format(
                totalMes.divide(BigDecimal.valueOf(totalVendas), 2, BigDecimal.ROUND_HALF_UP)
            ));
        }
        
    } catch (NumberFormatException e) {
        relatorio.append("Erro: Mês e Ano devem ser números válidos.\n");
    } catch (Exception e) {
        relatorio.append("Erro ao gerar relatório: ").append(e.getMessage()).append("\n");
        e.printStackTrace();
    }
}
    
    
    private void exportarRelatorio() {
        if (txtRelatorio.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Gere um relatório antes de exportar.", 
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JOptionPane.showMessageDialog(this, 
            "Funcionalidade: Exportar PDF\n" +
            "O relatório será exportado em formato PDF.\n" +
            "Total de linhas: " + txtRelatorio.getText().split("\n").length, 
            "Exportar Relatório", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}
