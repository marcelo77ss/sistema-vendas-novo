/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.model.Cliente;
import com.sistemavendas.util.HibernateUtil;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 */
public class ClienteDAO {
    
    public void salvar(Cliente cliente) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            session.save(cliente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao salvar cliente", e);
        } finally {
            session.close();
        }
    }
    
    public Cliente buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Cliente.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar cliente por ID", e);
        }
    }
    
    public List<Cliente> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Cliente ORDER BY nome", Cliente.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar clientes", e);
        }
    }
    
    public List<Cliente> listarAtivos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Cliente WHERE ativo = true ORDER BY nome", Cliente.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar clientes ativos", e);
        }
    }
    
    
    
    public List<Cliente> pesquisarPorCpfParcial(String cpfParcial) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Cliente WHERE ativo = true AND cpf LIKE :cpf ORDER BY nome";
            Query<Cliente> query = session.createQuery(hql, Cliente.class);
            query.setParameter("cpf", "%" + cpfParcial + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar clientes por CPF parcial", e);
        }
    }

    
    public void atualizar(Cliente cliente) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(cliente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao atualizar cliente", e);
        }
    }
    
        public void excluir(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            
            // EXCLUSÃO LÓGICA - marca como inativo em vez de deletar
            Cliente cliente = session.get(Cliente.class, id);
            if (cliente != null) {
                cliente.setAtivo(false); // Marca como inativo
                session.update(cliente); // Atualiza no banco
                System.out.println("✅ Cliente marcado como inativo: " + cliente.getNome());
            }
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao excluir cliente", e);
        }
    }
    
    // MÉTODOS PARA PESQUISA NA VENDA
    public List<Cliente> buscarAtivosPorNome(String nome) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Cliente WHERE ativo = true AND LOWER(nome) LIKE LOWER(:nome) ORDER BY nome";
            Query<Cliente> query = session.createQuery(hql, Cliente.class);
            query.setParameter("nome", "%" + nome + "%");
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar clientes por nome", e);
        }
    }
    
    public Cliente buscarAtivoPorCpf(String cpf) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            cpf = cpf.replaceAll("[^\\d]", ""); // Remove formatação
            String hql = "FROM Cliente WHERE ativo = true AND cpf = :cpf";
            Query<Cliente> query = session.createQuery(hql, Cliente.class);
            query.setParameter("cpf", cpf);
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar cliente por CPF", e);
        }
    }
    
    
    public List<Cliente> pesquisarClientes(String texto) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Remove formatação para buscar CPF
            String textoLimpo = texto.replaceAll("[^\\d]", "");
            
            String hql = "FROM Cliente WHERE ativo = true AND " +
                        "(LOWER(nome) LIKE LOWER(:texto) OR " +
                        "cpf LIKE :textoLimpo OR " +
                        "cpf LIKE :texto) " +
                        "ORDER BY nome";
            
            Query<Cliente> query = session.createQuery(hql, Cliente.class);
            query.setParameter("texto", "%" + texto + "%");
            query.setParameter("textoLimpo", "%" + textoLimpo + "%");
            
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao pesquisar clientes", e);
        }
    }
  
        public int contarTotal() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(c) FROM Cliente c";
            Long total = session.createQuery(hql, Long.class).uniqueResult();
            return total != null ? total.intValue() : 0;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao contar clientes", e);
        }
    }
}