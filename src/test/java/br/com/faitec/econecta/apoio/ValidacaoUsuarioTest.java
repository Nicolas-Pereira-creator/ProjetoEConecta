package br.com.faitec.econecta.apoio;

import br.com.faitec.econecta.cadastros.Usuario;
import java.util.List;

/** Teste executável sem dependências externas: execute o método main. */
public class ValidacaoUsuarioTest {
    private static Usuario usuario(String nome, String email, String telefone, String cpf, String senha, String cidade) {
        return new Usuario(nome, email, telefone, cpf, senha, "pf", "usercomum", cidade);
    }

    private static void validar(String nome, String cidade, String telefone, String cpf, String senha) {
        ValidacaoUsuario.validar(usuario(nome, "teste@example.test", telefone, cpf, senha, cidade), List.of(), -1);
    }

    private static void rejeitar(Runnable acao) {
        try { acao.run(); } catch (IllegalArgumentException esperado) { return; }
        throw new AssertionError("Deveria rejeitar os dados inválidos");
    }

    public static void main(String[] args) {
        String cpf = "529.982.247-25", telefone = "(35) 999884233", cidade = "Santa Rita do Sapucaí";
        validar("João", cidade, telefone, cpf, "12345");
        validar("Abcdefghijklmno", "Abcdefghij", telefone, "52998224725", "12345");
        rejeitar(() -> validar("Ana", cidade, telefone, cpf, "12345"));
        rejeitar(() -> validar("Abcdefghijklmnop", cidade, telefone, cpf, "12345"));
        rejeitar(() -> validar("João1", cidade, telefone, cpf, "12345"));
        rejeitar(() -> validar("João", "Abcdefghi", telefone, cpf, "12345"));
        rejeitar(() -> validar("João", "Abcdefghij2", telefone, cpf, "12345"));
        rejeitar(() -> validar("João", cidade, "(35) 99884233", cpf, "12345"));
        rejeitar(() -> validar("João", cidade, "(35) 99988423a", cpf, "12345"));
        rejeitar(() -> validar("João", cidade, telefone, cpf, "1234"));
        for (String invalido : List.of("11111111111", "00000000000", "52998224724", "52998224735", "5299822472", "abc52998224725"))
            rejeitar(() -> validar("João", cidade, telefone, invalido, "12345"));
        Usuario original = usuario("João", "Teste@Example.Test", telefone, cpf, "12345", cidade);
        Usuario duplicado = usuario("Maria", "teste@example.test", telefone, cpf, "12345", cidade);
        rejeitar(() -> ValidacaoUsuario.validar(duplicado, List.of(original), -1));
        ValidacaoUsuario.validar(original, List.of(original), 0);
        System.out.println("OK: limites, acentos, CPF, telefone, senha e unicidade de e-mail.");
    }
}
