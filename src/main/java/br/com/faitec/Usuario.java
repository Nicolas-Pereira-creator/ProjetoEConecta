package com.example.econecta;

import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private String nome;
    private String email;
    private String telefone;
    private String senha;
    private String documento;
    private String fotoPerfil;
    private String localizacao;
    private String statusCadastro;
    private TermoResponsabilidade termoResponsabilidade;
    private final List<Doacao> doacoes = new ArrayList<>();
    private final List<Solicitacao> solicitacoes = new ArrayList<>();

    public Usuario(String nome, String email, String telefone, String senha, String documento,
                   String fotoPerfil, String localizacao, String statusCadastro,
                   TermoResponsabilidade termoResponsabilidade) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.senha = senha;
        this.documento = documento;
        this.fotoPerfil = fotoPerfil;
        this.localizacao = localizacao;
        this.statusCadastro = statusCadastro;
        this.termoResponsabilidade = termoResponsabilidade;
    }

    public void cadastrarUsuario() {
        statusCadastro = "Ativo";
    }

    public boolean validarIdentidade() {
        return documento != null && !documento.isBlank()
                && email != null && email.contains("@")
                && termoResponsabilidade != null
                && termoResponsabilidade.aceitarTermo();
    }

    public void atualizarPerfil(String telefone, String localizacao) {
        this.telefone = telefone;
        this.localizacao = localizacao;
    }

    public void cadastrarDoacao(Doacao doacao) {
        doacoes.add(doacao);
    }

    public void solicitarDoacao(Solicitacao solicitacao) {
        solicitacoes.add(solicitacao);
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getDocumento() {
        return documento;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public String getStatusCadastro() {
        return statusCadastro;
    }

    @Override
    public String toString() {
        return nome + " - " + localizacao;
    }
}
