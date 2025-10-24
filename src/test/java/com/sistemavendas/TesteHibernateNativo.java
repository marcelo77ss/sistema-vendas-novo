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
public class TesteHibernateNativo {
    
    public static void main(String[] args) {
        System.out.println("=== TESTE HIBERNATE NATIVO ===");
        
        Session session = null;
        Transaction transaction = null;
        
        try {
            // 1. Obter Session
            session = HibernateUtil.getSessionFactory().openSession();
            System.out.println("✅ Session obtida com sucesso!");
            
            // 2. CRIAR - Salvar funcionário
            System.out.println("\n--- CRIANDO FUNCIONÁRIO ---");
            Funcionario admin = new Funcionario();
            admin.setNome("Administrador Sistema");
            admin.setEmail("admin@sistema.com");
            admin.setTelefone("(11) 9999-8888");
            admin.setCargo("Gerente");
            admin.setSalario(5000.0);
            admin.setUsuario("admin");
            admin.setSenha("admin123");
            admin.setPermissao(Funcionario.Permissao.ADMIN);
            
            transaction = session.beginTransaction();
            session.save(admin);
            transaction.commit();
            System.out.println("✅ Funcionário salvo - ID: " + admin.getId());
            
            // 3. LER - Buscar funcionário
            System.out.println("\n--- LENDO FUNCIONÁRIO ---");
            Funcionario encontrado = session.get(Funcionario.class, admin.getId());
            System.out.println("✅ Funcionário encontrado: " + encontrado.getNome());
            System.out.println("   Usuário: " + encontrado.getUsuario());
            System.out.println("   Cargo: " + encontrado.getCargo());
            
            // 4. LISTAR - Todos os funcionários
            System.out.println("\n--- LISTANDO FUNCIONÁRIOS ---");
            List<Funcionario> funcionarios = session.createQuery("FROM Funcionario", Funcionario.class).list();
            System.out.println("✅ Total de funcionários: " + funcionarios.size());
            for (Funcionario f : funcionarios) {
                System.out.println("   - " + f.getNome() + " (" + f.getUsuario() + ")");
            }
            
            System.out.println("\n🎉 HIBERNATE NATIVO FUNCIONANDO!");
            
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

