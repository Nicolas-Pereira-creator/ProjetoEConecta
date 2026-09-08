package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.cadastros.Usuario;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ControladorArquivoUsuario {
    private static final Path ARQUIVO_USUARIOS = Path.of("usuarios.txt");

    // Salva um usuário por linha: nome;email;telefone;cpf/cnpj;senha;tipo;tipoCadastro.
    public static void salvarUsuario(Usuario usuario) throws IOException {
        validarCampo(usuario.getNome());
        validarCampo(usuario.getEmail());
        validarCampo(usuario.getTelefone());
        validarCampo(usuario.getCpfCnpj());
        validarCampo(usuario.getSenha());
        validarCampo(usuario.getTipo());
        validarCampo(usuario.getTipoCadastro());

        String linha = String.join(";", usuario.getNome(), usuario.getEmail(),
                usuario.getTelefone(), usuario.getCpfCnpj(), usuario.getSenha(), usuario.getTipo(),
                usuario.getTipoCadastro())
                + System.lineSeparator();
        Files.writeString(ARQUIVO_USUARIOS, linha,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static List<Usuario> lerUsuarios() throws IOException {
        List<Usuario> usuarios = new ArrayList<>();

        if (Files.notExists(ARQUIVO_USUARIOS)) {
            return usuarios;
        }

        for (String linha : Files.readAllLines(ARQUIVO_USUARIOS)) {
            if (linha.isBlank()) {
                continue;
            }

            String[] campos = linha.split(";", -1);
            if (campos.length != 7) {
                throw new IOException("Use o formato nome;email;telefone;cpf/cnpj;senha;tipo;tipoCadastro no arquivo usuarios.txt.");
            }
            for (String campo : campos) {
                validarCampo(campo);
            }
            usuarios.add(new Usuario(campos[0], campos[1], campos[2], campos[3], campos[4], campos[5], campos[6]));
        }
        return usuarios;
    }

    private static void validarCampo(String valor) throws IOException {
        if (valor == null || valor.isBlank() || valor.contains(";")
                || valor.contains("\n") || valor.contains("\r")) {
            throw new IOException("Os campos devem estar preenchidos e não podem conter ';' ou quebras de linha.");
        }
    }
}
