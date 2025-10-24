/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.dao.ClienteDAO;
import com.sistemavendas.model.Cliente;
import java.util.List;

/**
 *
 * @author marce
 */
public class TesteCliente {
    
        public static void main(String[] args) {
        System.out.println("=== TESTE CLIENTE ===");
        
        try {
            ClienteDAO dao = new ClienteDAO();
            
            // 1. Criar clientes
            System.out.println("--- CRIANDO CLIENTES ---");
            
            Cliente cliente1 = new Cliente();
            cliente1.setNome("João Silva");
            cliente1.setEmail("joao@email.com");
            cliente1.setTelefone("(11) 9999-8888");
            cliente1.setCpf("123.456.789-00");
            cliente1.setEndereco("Rua A, 123 - Centro");
            dao.salvar(cliente1);
            
            Cliente cliente2 = new Cliente();
            cliente2.setNome("Maria Santos");
            cliente2.setEmail("maria@email.com");
            cliente2.setTelefone("(11) 7777-6666");
            cliente2.setCpf("987.654.321-00");
            cliente2.setEndereco("Av. B, 456 - Jardim");
            dao.salvar(cliente2);
            
            // 2. Listar todos
            System.out.println("\n--- LISTANDO CLIENTES ---");
            List<Cliente> clientes = dao.listarTodos();
            System.out.println("Total de clientes: " + clientes.size());
            
            for (Cliente c : clientes) {
                System.out.println(" - " + c.getNome() + " | " + c.getCpf() + " | " + c.getDataCadastro());
            }
            
            // 3. Buscar por CPF
            System.out.println("\n--- BUSCANDO POR CPF ---");
            Cliente encontrado = dao.buscarAtivoPorCpf("123.456.789-00");
            if (encontrado != null) {
                System.out.println("Cliente encontrado: " + encontrado.getNome());
            }
            
            System.out.println("\n🎉 SISTEMA DE CLIENTES FUNCIONANDO!");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            com.sistemavendas.util.HibernateUtil.shutdown();
        }
    }
}

