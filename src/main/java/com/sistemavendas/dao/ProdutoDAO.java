/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.model.Produto;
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
public class ProdutoDAO {
    
        public void salvar(Produto produto) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            session.save(produto);
            transaction.commit();
            System.out.println("✅ Produto salvo: " + produto.getNome());
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao salvar produto", e);
        } finally {
            session.close();
        }
    }
    
            public Produto buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Produto produto = session.get(Produto.class, id);
            if (produto != null) {
                System.out.println("Produto encontrado - ID: " + produto.getId() + 
                    ", Nome: " + produto.getNome() + 
                    ", Estoque: " + produto.getEstoque());
            }
            return produto;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    
           public List<Produto> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Produto p ORDER BY p.nome";
            List<Produto> produtos = session.createQuery(hql, Produto.class).getResultList();
            
            // Debug: mostrar produtos carregados
            System.out.println("=== PRODUTOS DO BANCO ===");
            for (Produto p : produtos) {
                System.out.println("ID: " + p.getId() + 
                    ", Nome: " + p.getNome() + 
                    ", Estoque: " + p.getEstoque() + 
                    ", Preço: " + p.getPreco());
            }
            
            return produtos;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Produto> listarComEstoque() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Produto p WHERE p.estoque > 0 ORDER BY p.nome";
            return session.createQuery(hql, Produto.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public void atualizar(Produto produto) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(produto);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Erro ao atualizar produto: " + e.getMessage());
        }
    }
 
    public void excluir(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Produto produto = session.get(Produto.class, id);
            if (produto != null) {
                session.delete(produto);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Erro ao excluir produto: " + e.getMessage());
        }
    }
    
    public List<Produto> buscarPorCategoria(String categoria) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<Produto> query = session.createQuery(
                "FROM Produto WHERE categoria = :categoria ORDER BY nome", 
                Produto.class
            );
            query.setParameter("categoria", categoria);
            
            return query.list();
        } finally {
            session.close();
        }
    }
    
    public int calcularTotalEstoque() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        String hql = "SELECT SUM(p.estoque) FROM Produto p";
        Long total = session.createQuery(hql, Long.class).uniqueResult();
        return total != null ? total.intValue() : 0;
    } catch (Exception e) {
        e.printStackTrace();
        return 0;
    }
}
    
     public Produto pesquisarPorCodigo(String codigo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Produto p WHERE p.codigo = :codigo";
            return session.createQuery(hql, Produto.class)
                .setParameter("codigo", codigo)
                .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
 
    public void atualizarEstoque(Integer produtoId, Integer quantidade) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            Produto produto = session.get(Produto.class, produtoId);
            if (produto != null) {
                produto.setEstoque(produto.getEstoque() + quantidade);
                session.update(produto);
                System.out.println("✅ Estoque atualizado: " + produto.getNome() + " = " + produto.getEstoque());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao atualizar estoque", e);
        } finally {
            session.close();
        }
    }
}
