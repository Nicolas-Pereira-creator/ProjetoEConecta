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

import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public class ControladorTelaMinhasDoacoes {

    @FXML
    private ToggleGroup filtroStatus;

    @FXML
    private VBox listaDoacoes;

    @FXML
    private Label mensagem;

    @FXML
    private Label avisoAntigas;


    /*
     * Guarda somente as doações do usuário logado.
     */
    private List<Doacao> doacoes = List.of();


    @FXML
    private void initialize() {

        /*
         * Sempre mantém um filtro selecionado.
         */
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


    // =====================================================
    // CARREGAMENTO
    // =====================================================

    @FXML
    private void carregar() {

        try {

            List<Doacao> registros =
                    ControladorArquivoDoacao
                            .lerDoacoes();


            /*
             * Registros antigos podem ter sido gravados
             * antes da existência do campo "doador".
             */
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


            /*
             * Se não houver usuário logado,
             * não mostra nenhuma doação.
             */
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


    // =====================================================
    // FILTROS
    // =====================================================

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


        /*
         * Atualiza visualmente os botões dos filtros.
         */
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


        /*
         * Adiciona somente as doações correspondentes
         * ao filtro escolhido.
         */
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


    // =====================================================
    // LINHA DA DOAÇÃO
    // =====================================================

    private GridPane criarLinha(
            Doacao doacao
    ) {

        GridPane linha =
                new GridPane();


        linha.setHgap(16);

        linha.setAlignment(
                Pos.CENTER_LEFT
        );

        linha.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #dcefdc;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 10 16;"
        );


        /*
         * COLUNA FOTO
         */
        ColumnConstraints colunaFoto =
                new ColumnConstraints(82);

        colunaFoto.setMinWidth(82);
        colunaFoto.setPrefWidth(82);
        colunaFoto.setMaxWidth(82);


        /*
         * COLUNA DESCRIÇÃO
         */
        ColumnConstraints colunaDescricao =
                new ColumnConstraints();

        colunaDescricao.setHgrow(
                Priority.ALWAYS
        );

        colunaDescricao.setMinWidth(100);


        /*
         * COLUNA STATUS
         */
        ColumnConstraints colunaStatus =
                new ColumnConstraints(140);

        colunaStatus.setMinWidth(140);
        colunaStatus.setPrefWidth(140);
        colunaStatus.setMaxWidth(140);


        /*
         * COLUNA BOTÃO
         */
        ColumnConstraints colunaBotao =
                new ColumnConstraints(140);

        colunaBotao.setMinWidth(140);
        colunaBotao.setPrefWidth(140);
        colunaBotao.setMaxWidth(140);


        linha.getColumnConstraints()
                .setAll(
                        colunaFoto,
                        colunaDescricao,
                        colunaStatus,
                        colunaBotao
                );


        StackPane miniatura =
                criarMiniatura(doacao);


        Label texto =
                new Label(
                        doacao.descricao()
                );

        texto.setWrapText(true);

        texto.setMaxWidth(
                Double.MAX_VALUE
        );

        texto.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;"
        );


        String situacao =
                status(
                        doacao.status()
                );


        Label selo =
                criarSeloStatus(
                        situacao
                );


        Button detalhes =
                new Button(
                        "Ver detalhes"
                );


        detalhes.setMaxWidth(
                Double.MAX_VALUE
        );

        detalhes.setPrefHeight(40);


        detalhes.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #dcefdc;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );


        detalhes.setOnAction(
                evento ->
                        mostrarDetalhes(
                                doacao,
                                situacao
                        )
        );


        linha.add(
                miniatura,
                0,
                0
        );

        linha.add(
                texto,
                1,
                0
        );

        linha.add(
                selo,
                2,
                0
        );

        linha.add(
                detalhes,
                3,
                0
        );


        return linha;
    }


    // =====================================================
    // FOTO
    // =====================================================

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


        miniatura.setMinSize(76, 76);
        miniatura.setPrefSize(76, 76);
        miniatura.setMaxSize(76, 76);


        miniatura.setStyle(
                "-fx-background-color: #f2f4f5;" +
                "-fx-background-radius: 6;"
        );


        for (String caminho :
                doacao.fotos()) {

            try {

                Image imagem =
                        new Image(
                                Path.of(caminho)
                                        .toUri()
                                        .toString(),
                                76,
                                76,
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

                view.setFitWidth(76);
                view.setFitHeight(76);
                view.setPreserveRatio(true);


                miniatura
                        .getChildren()
                        .setAll(view);


                break;

            } catch (
                    IllegalArgumentException e
            ) {

                /*
                 * Caso a foto não exista,
                 * tenta carregar a próxima.
                 */
            }
        }


        return miniatura;
    }


    // =====================================================
    // STATUS
    // =====================================================

    private Label criarSeloStatus(
            String situacao
    ) {

        String cor =
                switch (situacao) {

                    case "Disponível" ->
                            "#ccebc8";

                    case "Reservada" ->
                            "#d5f1ff";

                    case "Concluído" ->
                            "#7fbe8d";

                    case "Recusada" ->
                            "#f7d1d1";

                    case "Em análise" ->
                            "#d4d4d4";

                    default ->
                            "#e0e0e0";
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


        selo.setStyle(
                "-fx-background-color: "
                        + cor
                        + ";"
                        + "-fx-background-radius: 12;"
                        + "-fx-padding: 10;"
                        + "-fx-font-weight: bold;"
        );


        return selo;
    }


    // =====================================================
    // DETALHES
    // =====================================================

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


    // =====================================================
    // NORMALIZAÇÃO DOS STATUS
    // =====================================================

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


    // =====================================================
    // MENU
    // =====================================================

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

        /*
         * Como já estamos nesta tela,
         * apenas atualizamos os dados.
         */
        carregar();
    }
}