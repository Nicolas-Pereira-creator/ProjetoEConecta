package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.cadastros.Usuario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ControladorArquivoUsuario {
    public static List<Usuario> lerUsuarios() throws IOException {
        List<Usuario> usuarios = new ArrayList<>();
        List<String> linhas;
        try {
            linhas = Files.readAllLines(Path.of("usuarios.txt"));
        } catch (NoSuchFileException e) {
            return usuarios;
        }

        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.isBlank()) {
                continue;
            }
            String[] campos = linha.split(";", -1);
            if (campos.length != 7 && campos.length != 8) {
                throw new IOException("A linha " + (i + 1) + " de usuarios.txt deve ter sete ou oito campos.");
            }
            for (String campo : campos) {
                if (campo.isBlank()) {
                    throw new IOException("Há um campo vazio na linha " + (i + 1) + " de usuarios.txt.");
                }
            }
            usuarios.add(new Usuario(campos[0], campos[1], campos[2], campos[3], campos[4], campos[5], campos[6],
                    campos.length == 8 ? campos[7] : ""));
        }
        return usuarios;
    }

    public static void salvarUsuario(String nome, String email, String telefone,
                                     String cpfCnpj, String senha, String tipo, String tipoCadastro) throws IOException {
        salvarUsuario(nome, email, telefone, cpfCnpj, senha, tipo, tipoCadastro, "");
    }

    public static void salvarUsuario(String nome, String email, String telefone,
                                     String cpfCnpj, String senha, String tipo, String tipoCadastro, String cidade) throws IOException {
        br.com.faitec.econecta.apoio.ValidacaoUsuario.validar(
                new Usuario(nome, email, telefone, cpfCnpj, senha, tipo, tipoCadastro, cidade), lerUsuarios(), -1);
        String[] campos = {nome, email, telefone, cpfCnpj, senha, tipo, tipoCadastro, cidade};
        for (String campo : campos) {
            if (campo == null || campo.isBlank() || campo.contains(";")
                    || campo.contains("\n") || campo.contains("\r")) {
                throw new IllegalArgumentException("Preencha todos os campos sem ponto e vírgula ou quebras de linha.");
            }
        }

        Path arquivo = Path.of("usuarios.txt");
        String separador = "";
        if (Files.exists(arquivo)) {
            String conteudo = Files.readString(arquivo);
            if (!conteudo.isEmpty() && !conteudo.endsWith("\n") && !conteudo.endsWith("\r")) {
                separador = System.lineSeparator();
            }
        }
        Files.writeString(arquivo, separador + String.join(";", campos) + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
