/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sistemavendas.util;

import com.sistemavendas.model.Funcionario;

/**
 *
 * @author marce
 */
public class SessionManager {
    
    
        private static SessionManager instance;
    private Funcionario funcionarioLogado;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void setFuncionarioLogado(Funcionario funcionario) {
        this.funcionarioLogado = funcionario;
    }
    
    public Funcionario getFuncionarioLogado() {
        return funcionarioLogado;
    }
    
    public void logout() {
        this.funcionarioLogado = null;
    }
}
