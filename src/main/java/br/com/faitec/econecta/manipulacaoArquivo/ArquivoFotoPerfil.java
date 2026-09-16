package br.com.faitec.econecta.manipulacaoArquivo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class ArquivoFotoPerfil {
    public static byte[] lerFoto(Path origem) throws IOException {
        if (Files.size(origem) > 10 * 1024 * 1024) {
            throw new IOException("Selecione uma foto de até 10 MB.");
        }
        BufferedImage imagem = ImageIO.read(origem.toFile());
        if (imagem == null) throw new IOException("Selecione uma imagem JPG ou PNG válida.");
        return converterPng(imagem);
    }

    public static byte[] converterPng(BufferedImage imagem) throws IOException {
        if (imagem == null) throw new IOException("A câmera não enviou uma imagem.");
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            if (!ImageIO.write(imagem, "png", saida)) throw new IOException("Não foi possível converter a foto.");
            return saida.toByteArray();
        }
    }

    public static Path caminho(String cpfCnpj) {
        try {
            String chave = cpfCnpj.replaceAll("[^0-9A-Za-z]", "");
            if (chave.isBlank()) throw new IllegalArgumentException("Informe o CPF/CNPJ para salvar a foto.");
            String nome = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(chave.getBytes(StandardCharsets.UTF_8)));
            return Path.of("dados", "perfis", nome + ".png");
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException(erro);
        }
    }

    public static void salvar(String cpfCnpj, byte[] foto) throws IOException {
        if (ImageIO.read(new ByteArrayInputStream(foto)) == null) throw new IOException("Foto inválida.");
        Path destino = caminho(cpfCnpj);
        Files.createDirectories(destino.getParent());
        Files.write(destino, foto);
    }
}
