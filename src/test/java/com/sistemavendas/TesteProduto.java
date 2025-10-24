/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.dao.ProdutoDAO;
import com.sistemavendas.model.Produto;
import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author marce
 */
public class TesteProduto {
    
        public static void main(String[] args) {
        System.out.println("=== TESTE PRODUTO ===");
        
        try {
            ProdutoDAO dao = new ProdutoDAO();
            
            // 1. Criar produtos
            System.out.println("--- CRIANDO PRODUTOS ---");
            
            Produto produto1 = new Produto();
            produto1.setNome("Notebook Dell");
            produto1.setDescricao("Notebook Dell i5 8GB RAM 256GB SSD");
            produto1.setPreco(new BigDecimal("2500.00"));
            produto1.setEstoque(10);
            produto1.setCategoria("Informática");
            dao.salvar(produto1);
            
            Produto produto2 = new Produto();
            produto2.setNome("Mouse Gamer");
            produto2.setDescricao("Mouse RGB 4800DPI");
            produto2.setPreco(new BigDecimal("150.00"));
            produto2.setEstoque(25);
            produto2.setCategoria("Informática");
            dao.salvar(produto2);
            
            Produto produto3 = new Produto();
            produto3.setNome("Teclado Mecânico");
            produto3.setDescricao("Teclado mecânico RGB switches blue");
            produto3.setPreco(new BigDecimal("300.00"));
            produto3.setEstoque(15);
            produto3.setCategoria("Informática");
            dao.salvar(produto3);
            
            // 2. Listar todos
            System.out.println("\n--- LISTANDO TODOS OS PRODUTOS ---");
            List<Produto> produtos = dao.listarTodos();
            System.out.println("Total de produtos: " + produtos.size());
            
            for (Produto p : produtos) {
                System.out.println(" - " + p.getNome() + " | R$ " + p.getPreco() + " | Estoque: " + p.getEstoque());
            }
            
            // 3. Listar com estoque
            System.out.println("\n--- PRODUTOS COM ESTOQUE ---");
            List<Produto> comEstoque = dao.listarComEstoque();
            System.out.println("Produtos com estoque: " + comEstoque.size());
            
            // 4. Buscar por categoria
            System.out.println("\n--- PRODUTOS DA CATEGORIA INFORMÁTICA ---");
            List<Produto> informatica = dao.buscarPorCategoria("Informática");
            System.out.println("Produtos de informática: " + informatica.size());
            
            // 5. Atualizar estoque
            System.out.println("\n--- ATUALIZANDO ESTOQUE ---");
            if (!produtos.isEmpty()) {
                dao.atualizarEstoque(produtos.get(0).getId(), -2); // Vende 2 unidades
                dao.atualizarEstoque(produtos.get(0).getId(), 5);  // Compra 5 unidades
            }
            
            System.out.println("\n🎉 SISTEMA DE PRODUTOS FUNCIONANDO!");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            com.sistemavendas.util.HibernateUtil.shutdown();
        }
    }
}
