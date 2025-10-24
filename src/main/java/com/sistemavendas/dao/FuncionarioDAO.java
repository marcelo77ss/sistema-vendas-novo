/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.model.Funcionario;
import com.sistemavendas.util.HibernateUtil;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 */
public class FuncionarioDAO extends GenericDAO<Funcionario> {
    
    private GenericDAO genericDAO;
    
    public FuncionarioDAO() {
        this.genericDAO = new GenericDAO();
    }
    
    public void salvar(Funcionario funcionario) {
        genericDAO.salvar(funcionario);
    }
    
    public Funcionario buscarPorId(Long id) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        return session.get(Funcionario.class, id);
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}
    
        // No FuncionarioDAO.java
    public List<Funcionario> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Funcionario f ORDER BY f.nome";
            Query<Funcionario> query = session.createQuery(hql, Funcionario.class); // Adicione <Funcionario>
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public List<Funcionario> listarAtivos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Funcionario WHERE ativo = true ORDER BY nome", Funcionario.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar funcionários ativos", e);
        }
    }
    
    public void atualizar(Funcionario funcionario) {
    Transaction transaction = null;
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        transaction = session.beginTransaction();
        session.update(funcionario);
        transaction.commit();
    } catch (Exception e) {
        if (transaction != null) transaction.rollback();
        e.printStackTrace();
        throw new RuntimeException("Erro ao atualizar funcionário: " + e.getMessage());
    }
}
    
     
    public void excluir(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // EXCLUSÃO LÓGICA
            Funcionario funcionario = session.get(Funcionario.class, id);
            if (funcionario != null) {
                funcionario.setAtivo(false);
                session.update(funcionario);
                System.out.println("✅ Funcionário marcado como inativo: " + funcionario.getNome());
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Erro ao excluir funcionário", e);
        }
    }
     

    
    public Funcionario autenticar(String usuario, String senha) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Funcionario f WHERE f.usuario = :usuario AND f.senha = :senha AND f.ativo = true";
            Query<Funcionario> query = session.createQuery(hql, Funcionario.class);
            query.setParameter("usuario", usuario);
            query.setParameter("senha", senha);

            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public List<Funcionario> buscarPorPermissao(Funcionario.Permissao permissao) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<Funcionario> query = session.createQuery(
                "FROM Funcionario WHERE permissao = :permissao AND ativo = true ORDER BY nome", 
                Funcionario.class
            );
            query.setParameter("permissao", permissao);
            
            return query.list();
        } finally {
            session.close();
        }
    }
}