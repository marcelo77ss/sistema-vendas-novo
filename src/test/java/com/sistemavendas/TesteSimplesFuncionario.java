/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 *
 * @author marce
 */
public class TesteSimplesFuncionario {
    
    public static void main(String[] args) {
        System.out.println("=== TESTE SIMPLES FUNCIONARIO ===");
        
        EntityManagerFactory emf = null;
        EntityManager em = null;
        
        try {
            // 1. Criar EntityManager
            emf = Persistence.createEntityManagerFactory("sistema-vendas");
            em = emf.createEntityManager();
            
            System.out.println("✅ EntityManager criado com sucesso!");
            
            // 2. Testar se consegue criar a tabela
            System.out.println("Criando tabela funcionarios...");
            
            // 3. Fechar
            em.close();
            emf.close();
            
            System.out.println("🎉 Teste de configuração concluído!");
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
            if (emf != null) emf.close();
        }
    }
}

