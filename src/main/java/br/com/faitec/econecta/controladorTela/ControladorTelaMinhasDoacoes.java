package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;

import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public class ControladorTelaMinhasDoacoes {
    private static final double ALTURA_LINHA = 64;

    @FXML
    private ToggleGroup filtroStatus;

    @FXML
    private VBox listaDoacoes;

    @FXML
    private Label mensagem;

    @FXML
    private Label avisoAntigas;

    private List<Doacao> doacoes = List.of();


    @FXML
    private void initialize() {

        filtroStatus
                .selectedToggleProperty()
                .addListener(
                        (observavel, anterior, atual) -> {

                            if (atual == null
                                    && anterior != null) {

                                anterior.setSelected(true);

                                return;
                            }

                            atualizarLista();
                        }
                );


        carregar();
    }


    @FXML
    private void carregar() {

        try {

            List<Doacao> registros =
                    ControladorArquivoDoacao
                            .lerDoacoes();

            boolean existemAntigas =
                    registros.stream()
                            .anyMatch(
                                    d ->
                                            d.doador() == null
                                                    || d.doador()
                                                    .isBlank()
                            );


            avisoAntigas.setVisible(
                    existemAntigas
            );

            avisoAntigas.setManaged(
                    existemAntigas
            );


            String usuario =
                    SessaoUsuario.identificador();


            if (usuario.isBlank()) {

                doacoes = List.of();

            } else {

                doacoes =
                        registros.stream()

                                .filter(
                                        d ->
                                                usuario.equals(
                                                        d.doador()
                                                )
                                )

                                .toList();
            }


            atualizarLista();

        } catch (IOException e) {

            listaDoacoes
                    .getChildren()
                    .clear();


            mensagem.setText(
                    "Não foi possível carregar suas doações. "
                            + e.getMessage()
            );

            mensagem.setVisible(true);
            mensagem.setManaged(true);
        }
    }



    private void atualizarLista() {

        String filtro = "Todas";


        if (filtroStatus.getSelectedToggle()
                != null) {

            Object valor =
                    filtroStatus
                            .getSelectedToggle()
                            .getUserData();

            if (valor != null) {
                filtro = valor.toString();
            }
        }



        for (Toggle toggle :
                filtroStatus.getToggles()) {

            ToggleButton botao =
                    (ToggleButton) toggle;


            if (toggle.isSelected()) {

                botao.setStyle(
                        "-fx-background-color: #dff3e2;" +
                        "-fx-border-color: #65b873;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 16;" +
                        "-fx-cursor: hand;"
                );

            } else {

                botao.setStyle(
                        "-fx-background-color: white;" +
                        "-fx-border-color: #8d8d8d;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 16;" +
                        "-fx-cursor: hand;"
                );
            }
        }


        listaDoacoes
                .getChildren()
                .clear();



        for (Doacao doacao : doacoes) {

            String situacao =
                    status(doacao.status());


            if (
                    filtro.equals("Todas")
                            || situacao.equals(filtro)
            ) {

                listaDoacoes
                        .getChildren()
                        .add(
                                criarLinha(doacao)
                        );
            }
        }


        atualizarMensagem();
    }


    private void atualizarMensagem() {

        if (!listaDoacoes
                .getChildren()
                .isEmpty()) {

            mensagem.setVisible(false);
            mensagem.setManaged(false);

            return;
        }


        String usuario =
                SessaoUsuario.identificador();


        if (usuario.isBlank()) {

            mensagem.setText(
                    "Entre na sua conta para ver suas doações."
            );

        } else if (doacoes.isEmpty()) {

            mensagem.setText(
                    "Você ainda não possui doações vinculadas à sua conta."
            );

        } else {

            mensagem.setText(
                    "Nenhuma doação encontrada com esse status."
            );
        }


        mensagem.setVisible(true);
        mensagem.setManaged(true);
    }



    private GridPane criarLinha(
            Doacao doacao
    ) {

        GridPane linha =
                new GridPane();


        linha.setAlignment(
                Pos.CENTER_LEFT
        );

        linha.setMaxWidth(
                Double.MAX_VALUE
        );

        linha.setStyle(
                "-fx-background-color: white;" +
                "-fx-cursor: hand;"
        );

        ColumnConstraints colunaFoto =
                new ColumnConstraints();
        colunaFoto.setPercentWidth(12);

        ColumnConstraints colunaCategoria =
                new ColumnConstraints();
        colunaCategoria.setPercentWidth(18);

        ColumnConstraints colunaCidade =
                new ColumnConstraints();
        colunaCidade.setPercentWidth(34);

        ColumnConstraints colunaStatus =
                new ColumnConstraints();
        colunaStatus.setPercentWidth(22);

        ColumnConstraints colunaAcoes =
                new ColumnConstraints();
        colunaAcoes.setPercentWidth(14);


        linha.getColumnConstraints()
                .setAll(
                        colunaFoto,
                        colunaCategoria,
                        colunaCidade,
                        colunaStatus,
                        colunaAcoes
                );


        StackPane miniatura =
                criarMiniatura(doacao);


        Label categoria =
                new Label(
                        categoriaDaDoacao(doacao)
                );

        categoria.setWrapText(true);

        categoria.setMaxWidth(
                Double.MAX_VALUE
        );

        categoria.setAlignment(Pos.CENTER);
        categoria.setMinHeight(ALTURA_LINHA);
        categoria.setPrefHeight(ALTURA_LINHA);
        categoria.setMaxHeight(ALTURA_LINHA);
        categoria.setStyle(
                "-fx-text-fill: #222222;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: #74caff;" +
                "-fx-padding: 8;"
        );

        Label cidade =
                new Label(
                        cidadeDaDoacao(doacao)
                );

        cidade.setWrapText(true);
        cidade.setMaxWidth(Double.MAX_VALUE);
        cidade.setAlignment(Pos.CENTER);
        cidade.setMinHeight(ALTURA_LINHA);
        cidade.setPrefHeight(ALTURA_LINHA);
        cidade.setMaxHeight(ALTURA_LINHA);
        cidade.setStyle(
                "-fx-text-fill: #222222;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;" +
                "-fx-border-color: #74caff;" +
                "-fx-padding: 8;"
        );


        String situacao =
                status(
                        doacao.status()
                );


        Label selo =
                criarSeloStatus(
                        situacao
                );


        HBox acoes = criarAcoes(doacao, situacao);


        linha.add(
                miniatura,
                0,
                0
        );

        linha.add(categoria, 1, 0);
        linha.add(cidade, 2, 0);
        linha.add(selo, 3, 0);
        linha.add(acoes, 4, 0);


        return linha;
    }

    private String categoriaDaDoacao(Doacao doacao) {
        return textoOuPadrao(doacao.categoria(), "Não informada");
    }

    private String cidadeDaDoacao(Doacao doacao) {
        if (doacao.cidade() != null && !doacao.cidade().isBlank()) {
            return doacao.cidade();
        }

        String localizacao =
                doacao.localizacao();

        if (localizacao != null
                && !localizacao.isBlank()
                && !localizacao.equals(" / ")) {
            return localizacao;
        }

        return "Não informada";
    }

    private String textoOuPadrao(String texto, String padrao) {
        if (texto == null || texto.isBlank()) {
            return padrao;
        }

        return texto;
    }

    private void abrirDetalhes(Doacao doacao, String situacao) {
        try {
            ControladorDeCena.<ControladorTelaRevisaoRecurso>trocarCena(
                    "tela-cadastro-recursos2.fxml",
                    controller -> controller.visualizarDoacao(doacao, "tela-minhas-doacoes.fxml")
            );
        } catch (IOException | IllegalArgumentException erro) {
            new Alert(Alert.AlertType.ERROR, erro.getMessage()).showAndWait();
        }
    }

    private HBox criarAcoes(Doacao doacao, String situacao) {
        HBox acoes = new HBox(12);
        acoes.setAlignment(Pos.CENTER);
        acoes.setMinHeight(ALTURA_LINHA);
        acoes.setPrefHeight(ALTURA_LINHA);
        acoes.setMaxHeight(ALTURA_LINHA);
        acoes.setStyle("-fx-border-color: #74caff; -fx-padding: 8;");

        if ("Concluído".equals(situacao)) {
            Label vazio = new Label("—");
            vazio.setStyle("-fx-text-fill: #5D5D5D; -fx-font-size: 22px; -fx-font-weight: bold;");
            acoes.getChildren().add(vazio);
            return acoes;
        }

        Button visualizar = botaoIcone("Visualizar doação",
                "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5C21.27 7.61 17 4.5 12 4.5z M12 17a5 5 0 1 1 0-10 5 5 0 0 1 0 10z M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z",
                () -> abrirDetalhes(doacao, situacao));
        acoes.getChildren().add(visualizar);

        if ("Solicitada".equals(situacao)) {
            Button solicitacao = botaoIcone("Ver solicitação",
                    "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25z M20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
                    () -> abrirSolicitacao(doacao));
            acoes.getChildren().add(solicitacao);
        }

        return acoes;
    }

    private Button botaoIcone(String texto, String svg, Runnable acao) {
        SVGPath icone = new SVGPath();
        icone.setContent(svg);
        icone.setStyle("-fx-fill: #0958ff;");
        Button botao = new Button();
        botao.setGraphic(icone);
        botao.setAccessibleText(texto);
        botao.setTooltip(new Tooltip(texto));
        botao.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        botao.setOnAction(evento -> acao.run());
        return botao;
    }

    private void abrirSolicitacao(Doacao doacao) {
        try {
            ControladorDeCena.<ControladorTelaAnaliseSolicitacao>trocarCena(
                    ControladorTelaAnaliseSolicitacao.FXML_PATH,
                    controller -> controller.definirDoacao(doacao));
        } catch (IOException | IllegalArgumentException erro) {
            new Alert(Alert.AlertType.ERROR, erro.getMessage()).showAndWait();
        }
    }



    private StackPane criarMiniatura(
            Doacao doacao
    ) {

        Label semFoto =
                new Label(
                        "Sem foto"
                );

        semFoto.setStyle(
                "-fx-text-fill: #777777;" +
                "-fx-font-size: 11px;"
        );


        StackPane miniatura =
                new StackPane(
                        semFoto
                );


        miniatura.setMinHeight(ALTURA_LINHA);
        miniatura.setPrefHeight(ALTURA_LINHA);
        miniatura.setMaxHeight(ALTURA_LINHA);
        miniatura.setMaxWidth(Double.MAX_VALUE);


        miniatura.setStyle(
                "-fx-border-color: #74caff;" +
                "-fx-padding: 8;" +
                "-fx-background-color: white;"
        );


        for (String caminho :
                doacao.fotos()) {

            try {

                Image imagem =
                        new Image(
                                Path.of(caminho)
                                        .toUri()
                                        .toString(),
                                70,
                                44,
                                true,
                                true
                        );


                if (imagem.isError()) {
                    continue;
                }


                ImageView view =
                        new ImageView(
                                imagem
                        );

                view.setFitWidth(70);
                view.setFitHeight(44);
                view.setPreserveRatio(true);


                miniatura
                        .getChildren()
                        .setAll(view);


                break;

            } catch (
                    IllegalArgumentException e
            ) {
            }
        }


        return miniatura;
    }



    private Label criarSeloStatus(
            String situacao
    ) {

        String cor =
                switch (situacao) {

                    case "Disponível" ->
                            "#65b873";

                    case "Reservada" ->
                            "#1496f5";

                    case "Solicitada" ->
                            "#65b873";

                    case "Concluído" ->
                            "#d03939";

                    case "Recusada" ->
                            "#d03939";

                    case "Em análise" ->
                            "#ff9d27";

                    default ->
                            "#5D5D5D";
                };


        Label selo =
                new Label(
                        situacao
                );


        selo.setAlignment(
                Pos.CENTER
        );

        selo.setMaxWidth(
                Double.MAX_VALUE
        );
        selo.setMinHeight(ALTURA_LINHA);
        selo.setPrefHeight(ALTURA_LINHA);
        selo.setMaxHeight(ALTURA_LINHA);


        selo.setStyle(
                "-fx-text-fill: " + cor + ";"
                        + "-fx-border-color: #74caff;"
                        + "-fx-padding: 8;"
                        + "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
        );


        return selo;
    }



    private void mostrarDetalhes(
            Doacao doacao,
            String situacao
    ) {

        Alert alerta =
                new Alert(
                        Alert.AlertType.INFORMATION
                );


        alerta.setTitle(
                "Detalhes da doação"
        );


        alerta.setHeaderText(
                doacao.categoria()
                        + " — "
                        + situacao
        );


        alerta.setContentText(

                doacao.descricao()

                        + "\n\nQuantidade: "
                        + doacao.quantidade()

                        + "\nEstado do item: "
                        + estadoItemLegivel(
                        doacao.estadoItem()
                )

                        + "\nLocalização: "
                        + doacao.localizacao()

                        + "\nEndereço: "
                        + doacao.endereco()

                        + "\nContato: "
                        + doacao.contato()
        );


        alerta.showAndWait();
    }


    private static String status(
            String valor
    ) {

        if (valor == null
                || valor.isBlank()) {

            return "Em análise";
        }


        String normalizado =
                Normalizer
                        .normalize(
                                valor,
                                Normalizer.Form.NFD
                        )
                        .replaceAll(
                                "\\p{M}",
                                ""
                        )
                        .toLowerCase(
                                Locale.ROOT
                        )
                        .trim();


        return switch (normalizado) {

            case "disponivel" ->
                    "Disponível";

            case "reservado",
                 "reservada" ->
                    "Reservada";

            case "solicitado",
                 "solicitada" ->
                    "Solicitada";

            case "concluido",
                 "concluida",
                 "doado",
                 "doada" ->
                    "Concluído";

            case "recusado",
                 "recusada" ->
                    "Recusada";

            case "em analise",
                 "em_analise" ->
                    "Em análise";

            default ->
                    valor;
        };
    }


    private static String estadoItemLegivel(
            String estado
    ) {

        if (estado == null) {
            return "";
        }


        return switch (estado) {

            case "NOVO" ->
                    "Novo";

            case "OTIMO" ->
                    "Usado - ótimo estado";

            case "BOM" ->
                    "Usado - bom estado";

            case "SINAIS_DE_USO" ->
                    "Usado - com sinais de uso";

            default ->
                    estado;
        };
    }



    @FXML
    private void onInicioClick()
            throws IOException {

        ControladorDeCena.trocarCena(
                "tela-homepage.fxml"
        );
    }


    @FXML
    private void onDoarClick()
            throws IOException {

        ControladorDeCena.trocarCena(
                "tela-cadastro-recurso.fxml"
        );
    }


    @FXML
    private void onReceberClick()
            throws IOException {

        ControladorTelaHomePage
                .abrirReceber();
    }


    @FXML
    private void onMinhasDoacoesClick() {

        carregar();
    }
}
