package br.com.faitec.econecta.manipulacaoArquivo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda somente o nome de usuário, nunca a senha. */
public class ArquivoPreferenciaLogin {
    private final Path arquivo = Path.of("dados", "login", "usuario.txt");

    public String lerUsuario() throws IOException {
        return Files.exists(arquivo) ? Files.readString(arquivo) : "";
    }

    public void salvarUsuario(String usuario) throws IOException {
        Files.createDirectories(arquivo.getParent());
        Files.writeString(arquivo, usuario);
    }

    public void esquecerUsuario() throws IOException {
        Files.deleteIfExists(arquivo);
    }
}
