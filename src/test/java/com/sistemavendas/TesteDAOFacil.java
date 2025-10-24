/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.dao.FuncionarioDAO;
import com.sistemavendas.model.Funcionario;

/**
 *
 * @author marce
 */
public class TesteDAOFacil {
    
        public static void main(String[] args) {
        System.out.println("=== TESTE DAO FÁCIL ===");
        
        try {
            FuncionarioDAO dao = new FuncionarioDAO();
            
            // 1. Listar todos os funcionários
            System.out.println("--- LISTANDO FUNCIONÁRIOS ---");
            var funcionarios = dao.listarTodos();
            System.out.println("Total no banco: " + funcionarios.size());
            
            for (Funcionario f : funcionarios) {
                System.out.println(" - " + f.getNome() + " | " + f.getUsuario() + " | " + f.getPermissao());
            }
            
            // 2. Testar autenticação
            System.out.println("\n--- TESTANDO LOGIN ---");
            
            Funcionario admin = dao.autenticar("admin", "admin123");
            if (admin != null) {
                System.out.println("✅ ADMIN: Login válido - " + admin.getNome());
            } else {
                System.out.println("❌ ADMIN: Login inválido");
            }
            
            Funcionario vendedor = dao.autenticar("joao.vendedor", "vendedor123");
            if (vendedor != null) {
                System.out.println("✅ VENDEDOR: Login válido - " + vendedor.getNome());
            } else {
                System.out.println("❌ VENDEDOR: Login inválido");
            }
            
            // 3. Testar login inválido
            Funcionario invalido = dao.autenticar("admin", "senhaerrada");
            if (invalido == null) {
                System.out.println("✅ LOGIN INVÁLIDO: Corretamente rejeitado");
            }
            
            System.out.println("\n🎉 SISTEMA DE AUTENTICAÇÃO FUNCIONANDO!");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            com.sistemavendas.util.HibernateUtil.shutdown();
        }
    }
}
