package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ControladorTelaHomePage {

    public static final String FXML_PATH = "tela-homepage.fxml";

    @FXML
    private TextField campoBusca;

    @FXML
    private ComboBox<String> filtroCategoria;

    @FXML
    private ComboBox<String> filtroLocalizacao;

    @FXML
    private ComboBox<String> filtroEstado;

    @FXML
    private ComboBox<String> ordenarPor;

    @FXML
    private TilePane cardsDoacoes;

    @FXML
    private Label mensagemDoacoes;

    @FXML
    private ControladorMenuLateral menuLateralController;

    private List<Doacao> doacoes = List.of();

    @FXML
    private void initialize() {

        menuLateralController.selecionarInicio();

        ordenarPor.getItems().setAll(
                "Mais recentes",
                "Mais antigas",
                "Categoria A–Z",
                "Maior quantidade"
        );

        ordenarPor.setValue("Mais recentes");

        campoBusca.textProperty().addListener(
                (observavel, anterior, atual) -> atualizarCards()
        );

        filtroCategoria.valueProperty().addListener(
                (observavel, anterior, atual) -> atualizarCards()
        );

        filtroLocalizacao.valueProperty().addListener(
                (observavel, anterior, atual) -> atualizarCards()
        );

        filtroEstado.valueProperty().addListener(
                (observavel, anterior, atual) -> atualizarCards()
        );

        ordenarPor.valueProperty().addListener(
                (observavel, anterior, atual) -> atualizarCards()
        );

        carregarDoacoes();
    }

    @FXML
    private void onDoarClick() {

        try {

            ControladorDeCena.trocarCena(
                    "tela-cadastro-recurso.fxml"
            );

        } catch (IOException erro) {

            mostrarErro(
                    "Não foi possível abrir a tela de doação: "
                            + erro.getMessage()
            );

            erro.printStackTrace();
        }
    }

    @FXML
    private void onReceberClick() {

        exibirReceber();
    }

    public void exibirReceber() {

        carregarDoacoes();

        Platform.runLater(
                () -> campoBusca.requestFocus()
        );
    }

    public static void abrirReceber() throws IOException {

        ControladorDeCena
                .<ControladorTelaHomePage>trocarCena(
                        FXML_PATH,
                        ControladorTelaHomePage::exibirReceber
                );
    }

    private void carregarDoacoes() {

        try {

            doacoes = ControladorArquivoDoacao
                    .lerDoacoes()
                    .stream()
                    .filter(
                            doacao ->
                                    normalizar(
                                            doacao.status()
                                    ).equals("disponivel")
                    )
                    .toList();

            preencherFiltro(
                    filtroCategoria,
                    "Todas as categorias",
                    java.util.stream.Stream.concat(
                            br.com.faitec.econecta.apoio.CategoriasDoacao.OPCOES.stream(),
                            doacoes.stream().map(Doacao::categoria))
                            .toList()
            );

            preencherFiltro(
                    filtroLocalizacao,
                    "Cidade",
                    doacoes.stream()
                            .map(Doacao::cidade)
                            .toList()
            );

            preencherFiltro(
                    filtroEstado,
                    "Estado do item",
                    doacoes.stream()
                            .map(
                                    doacao ->
                                            estadoLegivel(
                                                    doacao.estadoItem()
                                            )
                            )
                            .toList()
            );

            atualizarCards();

        } catch (IOException erro) {

            doacoes = List.of();

            cardsDoacoes
                    .getChildren()
                    .clear();

            mensagemDoacoes.setText(
                    "Não foi possível carregar as doações. "
                            + erro.getMessage()
            );

            mensagemDoacoes.setVisible(true);
            mensagemDoacoes.setManaged(true);

            erro.printStackTrace();
        }
    }

    private void preencherFiltro(
            ComboBox<String> filtro,
            String titulo,
            List<String> valores
    ) {

        String anterior = filtro.getValue();

        filtro.getItems().setAll(titulo);

        filtro.getItems().addAll(
                valores.stream()
                        .filter(Objects::nonNull)
                        .filter(valor -> !valor.isBlank())
                        .distinct()
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .toList()
        );

        if (
                anterior != null
                        && filtro.getItems().contains(anterior)
        ) {

            filtro.setValue(anterior);

        } else {

            filtro.setValue(titulo);
        }
    }

    private boolean corresponde(
            ComboBox<String> filtro,
            String valor
    ) {

        return filtro.getValue() == null
                || filtro
                .getSelectionModel()
                .getSelectedIndex() <= 0
                || normalizar(filtro.getValue()).equals(normalizar(valor));
    }

    private void atualizarCards() {

        String busca =
                normalizar(
                        campoBusca.getText()
                );

        List<Doacao> resultado =
                new ArrayList<>(
                        doacoes.stream()

                                .filter(
                                        doacao ->
                                                normalizar(
                                                        doacao.descricao()
                                                                + " "
                                                                + doacao.categoria()
                                                                + " "
                                                                + doacao.localizacao()
                                                ).contains(busca)
                                )

                                .filter(
                                        doacao ->
                                                corresponde(
                                                        filtroCategoria,
                                                        doacao.categoria()
                                                )
                                )

                                .filter(
                                        doacao ->
                                                corresponde(
                                                        filtroLocalizacao,
                                                        doacao.cidade()
                                                )
                                )

                                .filter(
                                        doacao ->
                                                corresponde(
                                                        filtroEstado,
                                                        estadoLegivel(
                                                                doacao.estadoItem()
                                                        )
                                                )
                                )

                                .toList()
                );

        String ordem =
                ordenarPor.getValue();

        if ("Mais recentes".equals(ordem)) {

            Collections.reverse(resultado);

        } else if ("Categoria A–Z".equals(ordem)) {

            resultado.sort(
                    Comparator.comparing(
                            Doacao::categoria,
                            String.CASE_INSENSITIVE_ORDER
                    )
            );

        } else if ("Maior quantidade".equals(ordem)) {

            resultado.sort(
                    Comparator
                            .comparingInt(
                                    Doacao::quantidade
                            )
                            .reversed()
            );
        }

        cardsDoacoes
                .getChildren()
                .clear();

        for (Doacao doacao : resultado) {

            cardsDoacoes
                    .getChildren()
                    .add(
                            criarCard(doacao)
                    );
        }

        if (doacoes.isEmpty()) {

            mensagemDoacoes.setText(
                    "Ainda não há doações disponíveis. " +
                            "Que tal ser o primeiro a doar?"
            );

        } else {

            mensagemDoacoes.setText(
                    "Nenhuma doação encontrada para essa busca."
            );
        }

        boolean vazio =
                resultado.isEmpty();

        mensagemDoacoes.setVisible(vazio);
        mensagemDoacoes.setManaged(vazio);
    }

    private Button criarCard(
            Doacao doacao
    ) {

        StackPane foto =
                new StackPane(
                        new Label("Sem foto")
                );

        foto.setMinSize(196, 145);
        foto.setPrefSize(196, 145);
        foto.setMaxSize(196, 145);

        foto.setStyle(
                "-fx-background-color: #f5f7f8;"
        );

        if (doacao.fotos() != null) {

            for (String caminho : doacao.fotos()) {

                try {

                    Image imagem =
                            new Image(
                                    Path.of(caminho)
                                            .toUri()
                                            .toString(),
                                    196,
                                    145,
                                    true,
                                    true
                            );

                    if (imagem.isError()) {
                        continue;
                    }

                    ImageView view =
                            new ImageView(imagem);

                    view.setFitWidth(196);
                    view.setFitHeight(145);
                    view.setPreserveRatio(true);

                    foto
                            .getChildren()
                            .setAll(view);

                    break;

                } catch (IllegalArgumentException erro) {

                    erro.printStackTrace();
                }
            }
        }

        Label titulo =
                new Label(
                        doacao.descricao()
                );

        titulo.setMaxWidth(196);
        titulo.setPrefHeight(22);
        titulo.setWrapText(true);

        titulo.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;"
        );

        Label disponivel =
                new Label(
                        "Disponível"
                );

        disponivel.setAlignment(
                Pos.CENTER
        );

        disponivel.setMaxWidth(
                Double.MAX_VALUE
        );

        disponivel.setStyle(
                "-fx-background-color: #a5dfbb;" +
                        "-fx-text-fill: #17672b;" +
                        "-fx-border-color: #74caff;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 6;"
        );

        VBox conteudo =
                new VBox(
                        6,
                        foto,
                        titulo,
                        disponivel
                );

        conteudo.setAlignment(
                Pos.CENTER
        );

        Button card =
                new Button();

        card.setGraphic(
                conteudo
        );

        card.setAccessibleText(
                doacao.descricao()
                        + ", disponível, "
                        + doacao.localizacao()
        );

        card.setTooltip(
                new Tooltip(
                        doacao.descricao()
                                + "\n"
                                + doacao.localizacao()
                )
        );

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #74caff;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-cursor: hand;"
        );

        card.setOnAction(
                evento -> abrirSolicitacao(doacao)
        );

        return card;
    }

    private void abrirSolicitacao(
            Doacao doacao
    ) {

        try {

            ControladorDeCena
                    .<ControladorTelaSolicitarRecurso>trocarCena(

                            ControladorTelaSolicitarRecurso.FXML_PATH,

                            controller ->
                                    controller.definirDoacao(doacao)
                    );

        } catch (IOException erro) {

            mostrarErro(
                    "Não foi possível abrir a solicitação de recurso: "
                            + erro.getMessage()
            );

            erro.printStackTrace();
        }
    }

    private static String normalizar(
            String texto
    ) {

        return Normalizer
                .normalize(
                        texto == null
                                ? ""
                                : texto,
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
    }

    private static String estadoLegivel(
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

    private void mostrarErro(
            String mensagem
    ) {

        Alert alerta =
                new Alert(
                        Alert.AlertType.ERROR
                );

        alerta.setTitle(
                "E-Conecta"
        );

        alerta.setHeaderText(
                null
        );

        alerta.setContentText(
                mensagem
        );

        alerta.showAndWait();
    }
}
