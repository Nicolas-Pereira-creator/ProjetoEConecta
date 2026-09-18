package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotoPerfil;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;
import java.io.IOException;
import java.nio.file.Files;

public class ControladorPerfilUsuario {
    @FXML private HBox perfilUsuario;
    @FXML private Label nomeUsuario;
    @FXML private ImageView fotoUsuario;
    @FXML private SVGPath iconePadrao;

    @FXML private void initialize() {
        String nome = SessaoUsuario.nome();
        boolean conectado = !SessaoUsuario.identificador().isBlank();
        perfilUsuario.setVisible(conectado);
        perfilUsuario.setManaged(conectado);
        nomeUsuario.setText(nome);
        nomeUsuario.setTooltip(new Tooltip(nome));
        fotoUsuario.setAccessibleText("Foto de " + nome);
        if (!conectado) return;
        try (var entrada = Files.newInputStream(ArquivoFotoPerfil.caminho(SessaoUsuario.identificador()))) {
            Image imagem = new Image(entrada, 128, 128, true, true);
            if (imagem.isError() || imagem.getWidth() <= 0 || imagem.getHeight() <= 0) return;
            double lado = Math.min(imagem.getWidth(), imagem.getHeight());
            fotoUsuario.setViewport(new Rectangle2D((imagem.getWidth() - lado) / 2,
                    (imagem.getHeight() - lado) / 2, lado, lado));
            fotoUsuario.setImage(imagem);
            fotoUsuario.setVisible(true);
            iconePadrao.setVisible(false);
        } catch (IOException | IllegalArgumentException erro) {
            // Sem foto ou arquivo inválido: mantém o ícone padrão do FXML.
        }
    }
}
