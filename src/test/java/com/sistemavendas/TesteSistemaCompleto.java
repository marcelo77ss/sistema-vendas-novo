/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.dao.ClienteDAO;
import com.sistemavendas.dao.FuncionarioDAO;
import com.sistemavendas.dao.ProdutoDAO;
import com.sistemavendas.dao.VendaDAO;
import com.sistemavendas.model.Cliente;
import com.sistemavendas.model.Funcionario;
import com.sistemavendas.model.ItemVenda;
import com.sistemavendas.model.Produto;
import com.sistemavendas.model.Venda;
import java.util.List;

/**
 *
 * @author marce
 */
public class TesteSistemaCompleto {
    
        public static void main(String[] args) {
        System.out.println("=== TESTE SISTEMA COMPLETO - VENDA ===");
        
        try {
            // DAOs
            FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
            ClienteDAO clienteDAO = new ClienteDAO();
            ProdutoDAO produtoDAO = new ProdutoDAO();
            VendaDAO vendaDAO = new VendaDAO();
            
            // 1. Buscar dados existentes
            System.out.println("--- BUSCANDO DADOS EXISTENTES ---");
            
            Funcionario vendedor = funcionarioDAO.autenticar("joao.vendedor", "vendedor123");
            List<Cliente> clientes = clienteDAO.listarTodos();
            List<Produto> produtos = produtoDAO.listarComEstoque();
            
            System.out.println("Vendedor: " + vendedor.getNome());
            System.out.println("Clientes: " + clientes.size());
            System.out.println("Produtos com estoque: " + produtos.size());
            
            if (clientes.isEmpty() || produtos.isEmpty()) {
                System.out.println("❌ Necessário ter clientes e produtos para testar venda!");
                return;
            }
            
            // 2. Criar uma venda
            System.out.println("\n--- CRIANDO VENDA ---");
            
            Venda venda = new Venda();
            venda.setCliente(clientes.get(0)); // Primeiro cliente
            venda.setFuncionario(vendedor);
            venda.setFormaPagamento(Venda.FormaPagamento.CARTAO_CREDITO);
            
            // 3. Adicionar itens à venda
            System.out.println("--- ADICIONANDO ITENS ---");
            
            ItemVenda item1 = new ItemVenda(produtos.get(0), 2); // 2 unidades do primeiro produto
            venda.adicionarItem(item1);
            
            ItemVenda item2 = new ItemVenda(produtos.get(1), 1); // 1 unidade do segundo produto  
            venda.adicionarItem(item2);
            
            System.out.println("Itens da venda:");
            for (ItemVenda item : venda.getItens()) {
                System.out.println(" - " + item.getProduto().getNome() + " x " + item.getQuantidade() + " = R$ " + item.getSubtotal());
            }
            System.out.println("TOTAL: R$ " + venda.getTotal());
            
            // 4. Salvar venda
            vendaDAO.salvar(venda);
            
            // 5. Atualizar estoque
            System.out.println("\n--- ATUALIZANDO ESTOQUE ---");
            for (ItemVenda item : venda.getItens()) {
                produtoDAO.atualizarEstoque(item.getProduto().getId(), -item.getQuantidade());
            }
            
            // 6. Listar vendas
            System.out.println("\n--- LISTANDO VENDAS ---");
            List<Venda> vendas = vendaDAO.listarTodas();
            System.out.println("Total de vendas: " + vendas.size());
            
            for (Venda v : vendas) {
                System.out.println(" - Venda #" + v.getId() + " | " + v.getDataVenda() + " | R$ " + v.getTotal());
            }
            
            System.out.println("\n🎉 🎉 🎉 SISTEMA COMPLETO FUNCIONANDO! 🎉 🎉 🎉");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            com.sistemavendas.util.HibernateUtil.shutdown();
        }
    }
}
