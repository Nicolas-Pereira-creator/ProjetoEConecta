package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoSolicitacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.Properties;

public class ControladorTelaMinhasSolicitacoes {
    @FXML private VBox listaSolicitacoes;
    @FXML private Label mensagem;

    @FXML private void initialize() {
        carregar();
    }

    private void carregar() {
        if (SessaoUsuario.identificador().isBlank()) return;
        try {
            for (Properties pedido : ControladorArquivoSolicitacao.listar()) {
                if (!SessaoUsuario.identificador().equals(pedido.getProperty("solicitante"))) continue;
                listaSolicitacoes.getChildren().add(criarCard(pedido));
            }
            mensagem.setVisible(listaSolicitacoes.getChildren().isEmpty());
            mensagem.setManaged(mensagem.isVisible());
        } catch (IOException | IllegalArgumentException erro) {
            mensagem.setText("Não foi possível carregar suas solicitações.");
            mensagem.setVisible(true);
            mensagem.setManaged(true);
        }
    }

    private VBox criarCard(Properties pedido) {
        Label descricao = new Label(pedido.getProperty("descricao", "Recurso solicitado"));
        descricao.setWrapText(true);
        descricao.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label status = new Label("Status: " + statusLegivel(pedido.getProperty("status", "Solicitada")));
        Label local = new Label(pedido.getProperty("cidade", ""));
        local.setWrapText(true);

        VBox card = new VBox(8, descricao, status, local);
        if ("Aceita".equals(pedido.getProperty("status"))) {
            Button whatsapp = new Button("Conversar no WhatsApp");
            whatsapp.setStyle("-fx-background-color: #1AA20D; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 9 18; -fx-cursor: hand;");
            whatsapp.setOnAction(evento -> abrirWhatsAppDoDoador(pedido));
            card.getChildren().add(new HBox(whatsapp));
        }
        if (!pedido.getProperty("motivoEncerramento", "").isBlank()) {
            Label motivo = new Label("Motivo: " + pedido.getProperty("motivoEncerramento"));
            motivo.setWrapText(true);
            card.getChildren().add(motivo);
        }
        card.setStyle("-fx-padding: 18; -fx-border-color: #cce7cf; -fx-border-radius: 10;");
        return card;
    }

    private void abrirWhatsAppDoDoador(Properties pedido) {
        try {
            String telefone = ControladorArquivoUsuario.lerUsuarios().stream()
                    .filter(u -> u.getCpfCnpj().equals(pedido.getProperty("doador")))
                    .map(u -> u.getTelefone())
                    .findFirst()
                    .orElse("");
            String numero = telefone.replaceAll("\\D", "");
            if (numero.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Telefone do doador não encontrado.").showAndWait();
                return;
            }
            Thread navegador = new Thread(() -> {
                try {
                    if (!Desktop.isDesktopSupported()) throw new UnsupportedOperationException();
                    Desktop.getDesktop().browse(URI.create("https://wa.me/55" + numero));
                } catch (IOException | UnsupportedOperationException erro) {
                    Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,
                            "Não foi possível abrir o WhatsApp.").showAndWait());
                }
            }, "abrir-whatsapp");
            navegador.setDaemon(true);
            navegador.start();
        } catch (IOException | UnsupportedOperationException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir o WhatsApp.").showAndWait();
        }
    }

    private String statusLegivel(String status) {
        return switch (status) {
            case "Aceita" -> "Aceita";
            case "Finalizada" -> "Finalizada";
            case "Cancelada" -> "Cancelada";
            case "Recusada" -> "Recusada";
            default -> "Solicitada";
        };
    }
}
