package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;

public class ControladorTelaHomePage {

    public static final String FXML_PATH = "tela-homepage.fxml";

    /*
     * Usado quando outra tela quer abrir a Home
     * diretamente no modo "Receber".
     */
    private static boolean abrirModoReceber = false;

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
    private Button botaoInicio;

    @FXML
    private Button botaoDoar;

    @FXML
    private Button botaoReceber;

    @FXML
    private ImageView iconeInicio;

    @FXML
    private ImageView iconeDoar;

    @FXML
    private ImageView iconeReceber;

    private List<Doacao> doacoes = List.of();


    private static final String ESTILO_MENU =
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #333333;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;";


    private static final String ESTILO_MENU_SELECIONADO =
            "-fx-background-color: #0784E8;" +
            "-fx-background-radius: 28;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;";


    private static final ColorAdjust ICONE_BRANCO =
            new ColorAdjust(0, -1, 1, 0);


    @FXML
    private void initialize() {

        /*
         * Verifica se a Home foi aberta normalmente
         * ou através do botão Receber de outra tela.
         */
        boolean modoReceber = abrirModoReceber;
        abrirModoReceber = false;

        if (modoReceber) {
            selecionarMenu(botaoReceber);
        } else {
            selecionarMenu(botaoInicio);
        }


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


        /*
         * Se veio pelo botão Receber, coloca o cursor
         * automaticamente no campo de busca.
         */
        if (modoReceber) {
            Platform.runLater(() -> campoBusca.requestFocus());
        }
    }


    // =====================================================
    // MENU
    // =====================================================

    @FXML
    private void onInicioClick() {

        selecionarMenu(botaoInicio);

        carregarDoacoes();
    }


    @FXML
    private void onDoarClick() throws IOException {

        selecionarMenu(botaoDoar);

        ControladorDeCena.trocarCena(
                "tela-cadastro-recurso.fxml"
        );
    }


    @FXML
    private void onReceberClick() {

        selecionarMenu(botaoReceber);

        carregarDoacoes();

        campoBusca.requestFocus();
    }


    @FXML
    private void onMinhasDoacoesClick() throws IOException {

        ControladorDeCena.trocarCena(
                "tela-minhas-doacoes.fxml"
        );
    }


    /*
     * Este método pode ser chamado por outras telas.
     *
     * Exemplo:
     *
     * ControladorTelaHomePage.abrirReceber();
     */
    public static void abrirReceber() throws IOException {

        abrirModoReceber = true;

        ControladorDeCena.trocarCena(FXML_PATH);
    }


    // =====================================================
    // CARREGAMENTO DAS DOAÇÕES
    // =====================================================

    private void carregarDoacoes() {

        try {

            /*
             * Na Home aparecem somente as doações
             * que estão disponíveis.
             */
            doacoes = ControladorArquivoDoacao
                    .lerDoacoes()
                    .stream()
                    .filter(d ->
                            normalizar(d.status())
                                    .equals("disponivel")
                    )
                    .toList();


            preencherFiltro(
                    filtroCategoria,
                    "Categoria",
                    doacoes.stream()
                            .map(Doacao::categoria)
                            .toList()
            );


            preencherFiltro(
                    filtroLocalizacao,
                    "Localização",
                    doacoes.stream()
                            .map(Doacao::localizacao)
                            .toList()
            );


            preencherFiltro(
                    filtroEstado,
                    "Estado do item",
                    doacoes.stream()
                            .map(d -> estadoLegivel(d.estadoItem()))
                            .toList()
            );


            atualizarCards();

        } catch (IOException e) {

            doacoes = List.of();

            cardsDoacoes.getChildren().clear();

            mensagemDoacoes.setText(
                    "Não foi possível carregar as doações. "
                            + e.getMessage()
            );

            mensagemDoacoes.setVisible(true);
            mensagemDoacoes.setManaged(true);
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


        if (anterior != null
                && filtro.getItems().contains(anterior)) {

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
                || filtro.getSelectionModel()
                .getSelectedIndex() <= 0
                || filtro.getValue().equals(valor);
    }


    // =====================================================
    // FILTRAGEM DOS CARDS
    // =====================================================

    private void atualizarCards() {

        String busca = normalizar(campoBusca.getText());


        List<Doacao> resultado =
                new ArrayList<>(
                        doacoes.stream()

                                .filter(d ->
                                        normalizar(
                                                d.descricao()
                                                        + " "
                                                        + d.categoria()
                                                        + " "
                                                        + d.localizacao()
                                        ).contains(busca)
                                )

                                .filter(d ->
                                        corresponde(
                                                filtroCategoria,
                                                d.categoria()
                                        )
                                )

                                .filter(d ->
                                        corresponde(
                                                filtroLocalizacao,
                                                d.localizacao()
                                        )
                                )

                                .filter(d ->
                                        corresponde(
                                                filtroEstado,
                                                estadoLegivel(
                                                        d.estadoItem()
                                                )
                                        )
                                )

                                .toList()
                );


        String ordem = ordenarPor.getValue();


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
                    Comparator.comparingInt(
                            Doacao::quantidade
                    ).reversed()
            );
        }


        cardsDoacoes.getChildren().clear();


        for (Doacao doacao : resultado) {

            cardsDoacoes
                    .getChildren()
                    .add(criarCard(doacao));
        }


        if (doacoes.isEmpty()) {

            mensagemDoacoes.setText(
                    "Ainda não há doações disponíveis. "
                            + "Que tal ser o primeiro a doar?"
            );

        } else {

            mensagemDoacoes.setText(
                    "Nenhuma doação encontrada para essa busca."
            );
        }


        boolean vazio = resultado.isEmpty();

        mensagemDoacoes.setVisible(vazio);
        mensagemDoacoes.setManaged(vazio);
    }


    // =====================================================
    // CRIAÇÃO DOS CARDS
    // =====================================================

    private Button criarCard(Doacao doacao) {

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


        /*
         * Tenta carregar a primeira foto válida.
         */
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

                foto.getChildren().setAll(view);

                break;

            } catch (IllegalArgumentException e) {

                /*
                 * Caso uma imagem não exista,
                 * tenta a próxima.
                 */
            }
        }


        Label titulo =
                new Label(doacao.descricao());

        titulo.setMaxWidth(196);
        titulo.setPrefHeight(22);

        titulo.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );


        Label disponivel =
                new Label("Disponível");

        disponivel.setAlignment(Pos.CENTER);
        disponivel.setMaxWidth(Double.MAX_VALUE);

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

        conteudo.setAlignment(Pos.CENTER);


        Button card = new Button();

        card.setGraphic(conteudo);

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


        card.setOnAction(event -> mostrarDetalhes(doacao));


        return card;
    }


    private void mostrarDetalhes(Doacao doacao) {

        Alert detalhes =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        detalhes.setTitle(
                "Doação disponível"
        );

        detalhes.setHeaderText(
                doacao.categoria()
        );

        detalhes.setContentText(
                doacao.descricao()
                        + "\n\nQuantidade: "
                        + doacao.quantidade()

                        + "\nEstado: "
                        + estadoLegivel(
                        doacao.estadoItem()
                )

                        + "\nLocalização: "
                        + doacao.localizacao()

                        + "\nEndereço: "
                        + doacao.endereco()

                        + "\nContato: "
                        + doacao.contato()
        );

        detalhes.showAndWait();
    }


    // =====================================================
    // UTILITÁRIOS
    // =====================================================

    private static String normalizar(String texto) {

        return Normalizer
                .normalize(
                        texto == null ? "" : texto,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }


    private static String estadoLegivel(String estado) {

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
    // MENU VISUAL
    // =====================================================

    private void selecionarMenu(
            Button botaoSelecionado
    ) {

        botaoInicio.setStyle(
                ESTILO_MENU
        );

        botaoDoar.setStyle(
                ESTILO_MENU
        );

        botaoReceber.setStyle(
                ESTILO_MENU
        );


        iconeInicio.setEffect(null);
        iconeDoar.setEffect(null);
        iconeReceber.setEffect(null);


        botaoSelecionado.setStyle(
                ESTILO_MENU_SELECIONADO
        );


        if (botaoSelecionado == botaoInicio) {

            iconeInicio.setEffect(
                    ICONE_BRANCO
            );

        } else if (
                botaoSelecionado == botaoDoar
        ) {

            iconeDoar.setEffect(
                    ICONE_BRANCO
            );

        } else if (
                botaoSelecionado == botaoReceber
        ) {

            iconeReceber.setEffect(
                    ICONE_BRANCO
            );
        }
    }
} 