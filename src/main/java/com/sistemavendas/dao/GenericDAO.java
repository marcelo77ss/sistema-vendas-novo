/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.util.HibernateUtil;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 * @param <t>
 */
public class GenericDAO<t> {

        public void salvar(Object entity) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            session.save(entity);
            transaction.commit();
            System.out.println("✅ " + entity.getClass().getSimpleName() + " salvo com sucesso!");
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao salvar entidade", e);
        } finally {
            session.close();
        }
    }
    
    @SuppressWarnings("unchecked")
    public <T> T buscarPorId(Class<T> entityClass, Integer id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(entityClass, id);
        } finally {
            session.close();
        }
    }
    
    @SuppressWarnings("unchecked")
    public <T> List<T> listarTodos(Class<T> entityClass) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String className = entityClass.getSimpleName();
            Query<T> query = session.createQuery("FROM " + className, entityClass);
            return query.list();
        } finally {
            session.close();
        }
    }
    
    public void atualizar(Object entity) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            session.update(entity);
            transaction.commit();
            System.out.println("✅ " + entity.getClass().getSimpleName() + " atualizado");
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao atualizar entidade", e);
        } finally {
            session.close();
        }
    }
    
    public <T> void excluir(Class<T> entityClass, Integer id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            T entity = session.get(entityClass, id);
            if (entity != null) {
                session.delete(entity);
                System.out.println("✅ " + entityClass.getSimpleName() + " excluído");
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Erro ao excluir entidade", e);
        } finally {
            session.close();
        }
    }
}