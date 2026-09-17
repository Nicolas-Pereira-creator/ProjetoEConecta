package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ControladorTelaMinhasSolicitacoes {
    @FXML private VBox listaSolicitacoes;
    @FXML private Label mensagem;

    @FXML private void initialize() {
        Path pasta = Path.of("dados", "solicitacoes");
        if (SessaoUsuario.identificador().isBlank() || !Files.exists(pasta)) return;
        try (var arquivos = Files.list(pasta)) {
            for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".properties")).sorted().toList()) {
                Properties pedido = new Properties();
                try (var entrada = Files.newInputStream(arquivo)) { pedido.load(entrada); }
                if (!SessaoUsuario.identificador().equals(pedido.getProperty("solicitante"))) continue;
                Label descricao = new Label(pedido.getProperty("descricao", "Recurso solicitado"));
                descricao.setWrapText(true);
                descricao.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
                Label status = new Label("Status: " + pedido.getProperty("status", "Pendente"));
                Label local = new Label(pedido.getProperty("localizacao", ""));
                local.setWrapText(true);
                VBox card = new VBox(8, descricao, status, local);
                card.setStyle("-fx-padding: 18; -fx-border-color: #cce7cf; -fx-border-radius: 10;");
                listaSolicitacoes.getChildren().add(card);
            }
            mensagem.setVisible(listaSolicitacoes.getChildren().isEmpty());
            mensagem.setManaged(mensagem.isVisible());
        } catch (IOException | IllegalArgumentException erro) {
            mensagem.setText("Não foi possível carregar suas solicitações.");
            mensagem.setVisible(true);
            mensagem.setManaged(true);
        }
    }
}
