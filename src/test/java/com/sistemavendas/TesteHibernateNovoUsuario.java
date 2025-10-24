/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas;

import com.sistemavendas.model.Funcionario;
import com.sistemavendas.util.HibernateUtil;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 *
 * @author marce
 */
public class TesteHibernateNovoUsuario {
    
     public static void main(String[] args) {
        System.out.println("=== TESTE HIBERNATE - NOVO USUÁRIO ===");
        
        Session session = null;
        Transaction transaction = null;
        
        try {
            // 1. Obter Session
            session = HibernateUtil.getSessionFactory().openSession();
            System.out.println("✅ Session obtida com sucesso!");
            
            // 2. LISTAR funcionários existentes
            System.out.println("\n--- FUNCIONÁRIOS EXISTENTES ---");
            List<Funcionario> funcionarios = session.createQuery("FROM Funcionario", Funcionario.class).list();
            System.out.println("✅ Total de funcionários: " + funcionarios.size());
            for (Funcionario f : funcionarios) {
                System.out.println("   - ID: " + f.getId() + " | " + f.getNome() + " (" + f.getUsuario() + ")");
            }
            
            // 3. CRIAR - Novo funcionário com usuário DIFERENTE
            System.out.println("\n--- CRIANDO NOVO FUNCIONÁRIO ---");
            Funcionario vendedor = new Funcionario();
            vendedor.setNome("João Vendedor");
            vendedor.setEmail("joao@empresa.com");
            vendedor.setTelefone("(11) 8888-9999");
            vendedor.setCargo("Vendedor");
            vendedor.setSalario(2500.0);
            vendedor.setUsuario("joao.vendedor"); // USUÁRIO DIFERENTE
            vendedor.setSenha("vendedor123");
            vendedor.setPermissao(Funcionario.Permissao.VENDEDOR);
            
            transaction = session.beginTransaction();
            session.save(vendedor);
            transaction.commit();
            System.out.println("✅ Novo funcionário salvo - ID: " + vendedor.getId());
            
            // 4. LISTAR todos novamente
            System.out.println("\n--- TODOS OS FUNCIONÁRIOS ---");
            List<Funcionario> todosFuncionarios = session.createQuery("FROM Funcionario", Funcionario.class).list();
            System.out.println("✅ Total de funcionários: " + todosFuncionarios.size());
            for (Funcionario f : todosFuncionarios) {
                System.out.println("   - " + f.getNome() + " (" + f.getUsuario() + ") - " + f.getPermissao());
            }
            
            System.out.println("\n🎉 HIBERNATE FUNCIONANDO PERFEITAMENTE!");
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println("❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
            HibernateUtil.shutdown();
        }
    }
}

