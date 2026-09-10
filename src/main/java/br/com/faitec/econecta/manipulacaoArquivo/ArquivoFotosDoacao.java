package br.com.faitec.econecta.manipulacaoArquivo;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Fotos do rascunho atual, preservadas entre telas e execuções. */
public class ArquivoFotosDoacao {
    private final Path pasta;

    public ArquivoFotosDoacao() {
        this(Path.of("dados", "doacoes", "rascunho", "fotos"));
    }

    public ArquivoFotosDoacao(Path pasta) {
        this.pasta = pasta;
    }

    public List<Path> listar() throws IOException {
        if (!Files.exists(pasta)) return List.of();
        try (var arquivos = Files.list(pasta)) {
            return arquivos.filter(Files::isRegularFile).sorted().toList();
        }
    }

    public void remover(Path foto) throws IOException {
        Path diretorio = pasta.toAbsolutePath().normalize();
        Path arquivo = foto.toAbsolutePath().normalize();
        if (!diretorio.equals(arquivo.getParent()) || Files.isSymbolicLink(arquivo)) {
            throw new IOException("Só é possível remover fotos do rascunho da doação.");
        }
        Files.deleteIfExists(arquivo);
    }

    public Path adicionar(Path origem) throws IOException {
        String nome = origem.getFileName().toString();
        int ponto = nome.lastIndexOf('.');
        String extensao = ponto < 0 ? "" : nome.substring(ponto).toLowerCase(Locale.ROOT);
        if (!List.of(".jpg", ".jpeg", ".png").contains(extensao)) {
            throw new IOException("Selecione uma foto JPG ou PNG.");
        }
        if (Files.size(origem) > 10 * 1024 * 1024) {
            throw new IOException("Cada foto deve ter no máximo 10 MB.");
        }
        try (InputStream entrada = Files.newInputStream(origem)) {
            Image imagem = new Image(entrada, 160, 120, true, true);
            if (imagem.isError() || imagem.getWidth() == 0) {
                throw new IOException("O arquivo não contém uma imagem válida.");
            }
        }
        Files.createDirectories(pasta);
        Path destino = pasta.resolve(UUID.randomUUID() + extensao);
        Files.copy(origem, destino);
        return destino;
    }
}
