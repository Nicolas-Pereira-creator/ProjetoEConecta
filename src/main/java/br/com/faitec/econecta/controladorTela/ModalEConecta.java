package br.com.faitec.econecta.controladorTela;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.Optional;

final class ModalEConecta {
    private ModalEConecta() {}

    static void solicitacaoEnviada() {
        mostrar("Solicitação enviada", "#1AA20D",
                "Sua solicitação está aguardando a aprovação do doador.\n"
                        + "Após a aprovação, o WhatsApp do doador será disponibilizado\n"
                        + "para combinar a entrega.\n"
                        + "Acompanhe suas solicitações!",
                new ButtonType("OK"));
    }

    static void solicitacaoRecusada() {
        mostrar("Solicitação recusada", "#5A090A",
                "A solicitação de doação foi recusada. O solicitante será informado\n"
                        + "e o item continuará disponível para doação.",
                new ButtonType("OK"));
    }

    static boolean solicitacaoAceita() {
        ButtonType whatsapp = new ButtonType("Conversar no WhatsApp");
        Optional<ButtonType> resposta = mostrar("Solicitação aceita", "#1AA20D",
                "O contato foi liberado para que vocês\n"
                        + "possam combinar a entrega.",
                whatsapp);
        return resposta.filter(whatsapp::equals).isPresent();
    }

    private static Optional<ButtonType> mostrar(String titulo, String cor, String mensagem, ButtonType botaoPrincipal) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle(titulo);
        dialogo.getDialogPane().getButtonTypes().setAll(botaoPrincipal);
        dialogo.getDialogPane().setContent(conteudo(titulo, cor, mensagem));
        configurarDialogo(dialogo.getDialogPane(), cor);
        return dialogo.showAndWait();
    }

    private static BorderPane conteudo(String titulo, String cor, String mensagem) {
        Label cabecalho = new Label(titulo);
        cabecalho.setMaxWidth(Double.MAX_VALUE);
        cabecalho.setAlignment(Pos.CENTER);
        cabecalho.setStyle("-fx-background-color: " + cor + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 26px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 16 22;");

        Label corpo = new Label(mensagem);
        corpo.setWrapText(true);
        corpo.setAlignment(Pos.CENTER);
        corpo.setMaxWidth(780);
        corpo.setStyle("-fx-text-fill: #3f3f3f;"
                + "-fx-font-size: 25px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-alignment: center;");

        VBox area = new VBox(cabecalho, corpo);
        area.setSpacing(34);
        area.setAlignment(Pos.TOP_CENTER);
        area.setPadding(new Insets(0, 0, 28, 0));

        BorderPane raiz = new BorderPane(area);
        raiz.setPrefWidth(820);
        raiz.setPrefHeight(300);
        return raiz;
    }

    private static void configurarDialogo(DialogPane painel, String cor) {
        painel.setStyle("-fx-background-color: white;"
                + "-fx-border-color: #1f1f1f;"
                + "-fx-border-width: 2;"
                + "-fx-border-radius: 20;"
                + "-fx-background-radius: 20;"
                + "-fx-padding: 0;");

        painel.getButtonTypes().forEach(tipo -> {
            if (painel.lookupButton(tipo) instanceof Button botao) {
                botao.setStyle("-fx-background-color: " + ("#5A090A".equals(cor) ? "#5A090A" : "#1AA20D") + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 16px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 10;"
                        + "-fx-border-radius: 10;"
                        + "-fx-padding: 9 18;"
                        + "-fx-cursor: hand;");
            }
        });

        if (painel.lookup(".button-bar") != null) {
            painel.lookup(".button-bar").setStyle("-fx-padding: 0 26 14 0;");
        }
    }
}
