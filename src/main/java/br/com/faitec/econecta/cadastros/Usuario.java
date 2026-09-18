package br.com.faitec.econecta.cadastros;

public class Usuario {
    private String nome;
    private String email;
    private String telefone;
    private String cpfCnpj;
    private String senha;
    private String tipo;
    private String tipoCadastro;
    private String cidade;

    public Usuario(String nome, String email, String telefone, String cpfCnpj, String senha, String tipo, String tipoCadastro) {
        this(nome, email, telefone, cpfCnpj, senha, tipo, tipoCadastro, "");
    }

    public Usuario(String nome, String email, String telefone, String cpfCnpj, String senha, String tipo, String tipoCadastro, String cidade) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.cpfCnpj = cpfCnpj;
        this.senha = senha;
        this.tipo = tipo;
        this.tipoCadastro = tipoCadastro;
        this.cidade = cidade;
    }

    public String getNome() {
        return nome;
    }

    public String getCidade() { return cidade; }

    public String getSenha() {
        return senha;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public String getTipo() {
        return tipo;
    }

    public String getTipoCadastro() {
        return tipoCadastro;
    }
}
