/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.model.ItemVenda;
import com.sistemavendas.model.Produto;
import com.sistemavendas.model.Venda;
import com.sistemavendas.util.HibernateUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 */
public class VendaDAO {
    
    public void salvar(Venda venda) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // Salvar a venda
            session.save(venda);

            // Atualizar estoque dos produtos
            for (ItemVenda item : venda.getItens()) {
                Produto produto = item.getProduto();
                int novoEstoque = produto.getEstoque() - item.getQuantidade();
                produto.setEstoque(novoEstoque);
                session.update(produto);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Erro ao salvar venda: " + e.getMessage());
        }
    }

    public Venda buscarPorId(Integer id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(Venda.class, id);
        } finally {
            session.close();
        }
    }

   public double calcularTotalVendas() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        // CORREÇÃO: Use BigDecimal no query
        String hql = "SELECT SUM(v.total) FROM Venda v";
        BigDecimal total = session.createQuery(hql, BigDecimal.class).uniqueResult();
        return total != null ? total.doubleValue() : 0.0;
    } catch (Exception e) {
        e.printStackTrace();
        return 0.0;
    }
}

   public int contarVendasHoje() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.atTime(23, 59, 59);
        
        String hql = "SELECT COUNT(v) FROM Venda v WHERE v.dataVenda BETWEEN :inicio AND :fim";
        Long total = session.createQuery(hql, Long.class)
            .setParameter("inicio", inicioDia)
            .setParameter("fim", fimDia)
            .uniqueResult();
        
        return total != null ? total.intValue() : 0;
    } catch (Exception e) {
        e.printStackTrace();
        return 0;
    }
}
    public List<Venda> listarTodas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Venda v ORDER BY v.dataVenda DESC";
            return session.createQuery(hql, Venda.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Venda> listarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<Venda> query = session.createQuery(
                    "FROM Venda v WHERE v.dataVenda BETWEEN :inicio AND :fim ORDER BY v.dataVenda DESC",
                    Venda.class
            );
            query.setParameter("inicio", dataInicio.atStartOfDay());
            query.setParameter("fim", dataFim.plusDays(1).atStartOfDay());

            return query.list();
        } finally {
            session.close();
        }
    }

    public List<Venda> listarPorFuncionario(Integer funcionarioId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Query<Venda> query = session.createQuery(
                    "FROM Venda v WHERE v.funcionario.id = :funcionarioId ORDER BY v.dataVenda DESC",
                    Venda.class
            );
            query.setParameter("funcionarioId", funcionarioId);

            return query.list();
        } finally {
            session.close();
        }
    }
}
