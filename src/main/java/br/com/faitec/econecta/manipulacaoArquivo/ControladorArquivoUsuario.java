package br.com.faitec.econecta.manipulacaoArquivo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ControladorArquivoUsuario {
    public static void salvarUsuario(String nome, String email, String telefone,
                                     String cpfCnpj, String senha, String tipo, String tipoCadastro) throws IOException {
        String[] campos = {nome, email, telefone, cpfCnpj, senha, tipo, tipoCadastro};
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
