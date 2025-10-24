/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.model.Funcionario;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 *
 * @author marce
 */
public class TesteFuncionario {
    
     public static void main(String[] args) {
        System.out.println("=== TESTE ENTITY FUNCIONARIO ===");
        
        EntityManagerFactory emf = null;
        EntityManager em = null;
        
        try {
            // 1. Criar EntityManager
            emf = Persistence.createEntityManagerFactory("sistema-vendas");
            em = emf.createEntityManager();
            
            // 2. Criar funcionário
            Funcionario admin = new Funcionario();
            admin.setNome("Administrador do Sistema");
            admin.setEmail("admin@sistema.com");
            admin.setTelefone("(11) 9999-8888");
            admin.setCargo("Gerente");
            admin.setSalario(5000.0);
            admin.setUsuario("admin");
            admin.setSenha("admin123");
            admin.setPermissao(Funcionario.Permissao.ADMIN);
            
            // 3. Salvar no banco
            em.getTransaction().begin();
            em.persist(admin);
            em.getTransaction().commit();
            
            System.out.println("✅ Funcionário salvo com ID: " + admin.getId());
            System.out.println("✅ Nome: " + admin.getNome());
            System.out.println("✅ Usuário: " + admin.getUsuario());
            System.out.println("✅ Permissão: " + admin.getPermissao());
            
            System.out.println("🎉 ENTITY FUNCIONARIO TESTADA COM SUCESSO!");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
            if (emf != null) emf.close();
        }
    }
}



