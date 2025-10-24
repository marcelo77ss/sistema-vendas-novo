/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.dao;

import com.sistemavendas.model.Funcionario;
import com.sistemavendas.model.ItemVenda;
import com.sistemavendas.model.Venda;
import com.sistemavendas.util.HibernateUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.hibernate.Session;
import org.hibernate.query.Query;

/**
 *
 * @author marce
 */
public class RelatorioDAO {
    
        // Relatório de Vendas por Período
    public List<Object[]> getVendasPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT v.id, v.dataVenda, v.total, c.nome, f.nome " +
                        "FROM Venda v " +
                        "JOIN v.cliente c " +
                        "JOIN v.funcionario f " +
                        "WHERE v.dataVenda BETWEEN :inicio AND :fim " +
                        "ORDER BY v.dataVenda DESC";
            
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("inicio", dataInicio.atStartOfDay());
            query.setParameter("fim", dataFim.atTime(23, 59, 59));
            
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar vendas por período", e);
        }
    }
    
        // Relatório de Produtos Mais Vendidos - CORRIGIDO
    public List<Object[]> getProdutosMaisVendidos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREÇÃO: Consulta mais simples e compatível
            String hql = "SELECT p.nome, p.codigo, SUM(iv.quantidade), SUM(iv.quantidade * iv.precoUnitario) " +
                        "FROM ItemVenda iv " +
                        "JOIN iv.produto p " +
                        "GROUP BY p.id, p.nome, p.codigo " +
                        "ORDER BY SUM(iv.quantidade) DESC";
            
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar produtos mais vendidos", e);
        }
    }

    
    // Relatório de Clientes que Mais Compram
    public List<Object[]> getClientesQueMaisCompram() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c.nome, c.cpf, COUNT(v.id), SUM(v.total) " +
                        "FROM Venda v " +
                        "JOIN v.cliente c " +
                        "GROUP BY c.id, c.nome, c.cpf " +
                        "ORDER BY SUM(v.total) DESC";
            
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar clientes que mais compram", e);
        }
    }
    
     // Relatório de Estoque Crítico - CORRIGIDO
    public List<Object[]> getEstoqueCritico() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREÇÃO: Verifica se estoqueMinimo existe na tabela
            String hql = "SELECT p.nome, p.codigo, p.estoque, p.estoqueMinimo " +
                        "FROM Produto p " +
                        "WHERE (p.estoqueMinimo IS NOT NULL AND p.estoque <= p.estoqueMinimo) OR p.estoque <= 5 " +
                        "ORDER BY p.estoque ASC";
            
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            
            // Fallback: busca apenas produtos com estoque baixo
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                String hql = "SELECT p.nome, p.codigo, p.estoque, 5 " + // 5 como mínimo padrão
                            "FROM Produto p " +
                            "WHERE p.estoque <= 5 " +
                            "ORDER BY p.estoque ASC";
                
                Query<Object[]> query = session.createQuery(hql, Object[].class);
                return query.list();
            } catch (Exception e2) {
                throw new RuntimeException("Erro ao buscar estoque crítico", e2);
            }
        }
    }
    
     // Relatório de Faturamento Mensal - CORRIGIDO (sem funções complexas)
    public List<Object[]> getFaturamentoMensal(int mes, int ano) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // CORREÇÃO: Busca todas as vendas e agrupa manualmente
            String hql = "SELECT v FROM Venda v ORDER BY v.dataVenda";
            
            Query<Venda> query = session.createQuery(hql, Venda.class);
            List<Venda> todasVendas = query.list();
            
            // Filtra por mês/ano e agrupa por data
            Map<LocalDate, Object[]> resultado = new TreeMap<>();
            
            for (Venda venda : todasVendas) {
                LocalDateTime dataVenda = venda.getDataVenda();
                
                if (dataVenda.getMonthValue() == mes && dataVenda.getYear() == ano) {
                    LocalDate data = dataVenda.toLocalDate();
                    
                    if (!resultado.containsKey(data)) {
                        resultado.put(data, new Object[]{data, 0L, BigDecimal.ZERO});
                    }
                    
                    Object[] dadosDia = resultado.get(data);
                    dadosDia[1] = (Long) dadosDia[1] + 1L; // conta vendas
                    dadosDia[2] = ((BigDecimal) dadosDia[2]).add(venda.getTotal()); // soma total
                }
            }
            
            return new ArrayList<>(resultado.values());
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar faturamento mensal", e);
        }
    }
    
    
    // Método auxiliar para calcular totais
    public BigDecimal getTotalVendasPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT SUM(v.total) FROM Venda v " +
                        "WHERE v.dataVenda BETWEEN :inicio AND :fim";
            
            Query<BigDecimal> query = session.createQuery(hql, BigDecimal.class);
            query.setParameter("inicio", dataInicio.atStartOfDay());
            query.setParameter("fim", dataFim.atTime(23, 59, 59));
            
            return query.uniqueResult();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular total de vendas", e);
        }
    }
    
        // Método alternativo para Faturamento Mensal (se o anterior não funcionar)
    public List<Object[]> getFaturamentoMensalAlternativo(int mes, int ano) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Busca todas as vendas do mês e agrupa manualmente no Java
            String hql = "SELECT v.dataVenda, v.total " +
                        "FROM Venda v " +
                        "WHERE FUNCTION('MONTH', v.dataVenda) = :mes AND FUNCTION('YEAR', v.dataVenda) = :ano " +
                        "ORDER BY v.dataVenda";
            
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("mes", mes);
            query.setParameter("ano", ano);
            
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar faturamento mensal: " + e.getMessage(), e);
        }
    }
    
        // Relatório de Vendedores que Mais Vendem
    public List<Object[]> getVendedoresMaisVendem(int mes, int ano) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Busca todas as vendas do mês/ano especificado
            String hql = "SELECT v FROM Venda v WHERE FUNCTION('MONTH', v.dataVenda) = :mes AND FUNCTION('YEAR', v.dataVenda) = :ano";
            
            Query<Venda> query = session.createQuery(hql, Venda.class);
            query.setParameter("mes", mes);
            query.setParameter("ano", ano);
            
            List<Venda> vendas = query.list();
            
            // Agrupa por vendedor
            Map<Funcionario, Object[]> resultado = new HashMap<>();
            
            for (Venda venda : vendas) {
                Funcionario vendedor = venda.getFuncionario();
                
                if (!resultado.containsKey(vendedor)) {
                    resultado.put(vendedor, new Object[]{
                        vendedor.getNome(),
                        vendedor.getCargo(),
                        0L, // quantidade de vendas
                        BigDecimal.ZERO, // total vendido
                        0L // quantidade de itens vendidos
                    });
                }
                
                Object[] dadosVendedor = resultado.get(vendedor);
                dadosVendedor[2] = (Long) dadosVendedor[2] + 1L; // incrementa contador de vendas
                dadosVendedor[3] = ((BigDecimal) dadosVendedor[3]).add(venda.getTotal()); // soma total
                
                // Calcula quantidade total de itens vendidos por este vendedor
                long itensVendidos = venda.getItens().stream()
                    .mapToLong(ItemVenda::getQuantidade)
                    .sum();
                dadosVendedor[4] = (Long) dadosVendedor[4] + itensVendidos;
            }
            
            // Converte para lista e ordena por total vendido (decrescente)
            List<Object[]> resultadoOrdenado = new ArrayList<>(resultado.values());
            resultadoOrdenado.sort((a, b) -> {
                BigDecimal totalA = (BigDecimal) a[3];
                BigDecimal totalB = (BigDecimal) b[3];
                return totalB.compareTo(totalA); // ordena do maior para o menor
            });
            
            return resultadoOrdenado;
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao buscar vendedores que mais vendem", e);
        }
    }
    
    // No RelatorioDAO.java - método detalhado corrigido
    public List<Object[]> getVendedoresMaisVendemDetalhado(int mes, int ano) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Versão mais compatível sem subconsultas complexas
            String hql = "SELECT f.nome, f.cargo, COUNT(v.id), SUM(v.total) "
                    + "FROM Venda v "
                    + "JOIN v.funcionario f "
                    + "WHERE FUNCTION('MONTH', v.dataVenda) = :mes AND FUNCTION('YEAR', v.dataVenda) = :ano "
                    + "GROUP BY f.id, f.nome, f.cargo "
                    + "ORDER BY SUM(v.total) DESC";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            query.setParameter("mes", mes);
            query.setParameter("ano", ano);

            return query.list();

        } catch (Exception e) {
            e.printStackTrace();
            // ⚠️ CORREÇÃO: Chama o método simples do próprio DAO
            return getVendedoresMaisVendem(mes, ano);
        }
    }
}

