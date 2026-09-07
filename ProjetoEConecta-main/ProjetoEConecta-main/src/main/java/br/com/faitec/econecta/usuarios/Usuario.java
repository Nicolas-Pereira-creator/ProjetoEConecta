package br.com.faitec.econecta.usuarios;

import br.com.faitec.econecta.apoio.Identificacao;
import br.com.faitec.econecta.manipulacaoarquivo.ControladorArquivoIdentificacao;

public abstract class Usuario {
    private int id;
    private String tipo;
    private String nome;
    private String senha;

    public Usuario(String nome String senha,String tipo){
        this.tipo = tipo;
        this.nome = nome;
        this.senha = senha;

        Identificacao identificacao = ControladorArquivoIdentificacao.lerArquivoIdentificacao();
        this.id = identificacao.gerarIDUsuario();
        ControladorArquivoIdentificacao.salvarArquivoIdentificacao(identificacao);
    }

    public int getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getSenha() {
        return senha;
    }
}