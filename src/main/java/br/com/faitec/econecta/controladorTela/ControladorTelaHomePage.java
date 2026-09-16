package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

import java.io.IOException;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.geometry.Pos;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;

public class ControladorTelaHomePage {
    public static final String FXML_PATH = "tela-homepage.fxml";
    @FXML private TextField campoBusca;
    @FXML private ComboBox<String> filtroCategoria;
    @FXML private ComboBox<String> filtroLocalizacao;
    @FXML private ComboBox<String> filtroEstado;
    @FXML private ComboBox<String> ordenarPor;
    @FXML private TilePane cardsDoacoes;
    @FXML private Label mensagemDoacoes;
    private List<Doacao> doacoes = List.of();

    private static final String ESTILO_MENU =
            "-fx-background-color: transparent; -fx-text-fill: #333333; -fx-font-size: 18px; -fx-font-weight: bold;";

    private static final String ESTILO_MENU_SELECIONADO =
            "-fx-background-color: #0784E8; -fx-background-radius: 28; -fx-text-fill: #ffffff; -fx-font-size: 18px; -fx-font-weight: bold;";

    private static final ColorAdjust ICONE_BRANCO = new ColorAdjust(0, -1, 1, 0);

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

    @FXML
    private void initialize() {
        selecionarMenu(botaoInicio);
        ordenarPor.getItems().setAll("Mais recentes", "Mais antigas", "Categoria A–Z", "Maior quantidade");
        ordenarPor.setValue("Mais recentes");
        campoBusca.textProperty().addListener((o, a, b) -> atualizarCards());
        filtroCategoria.valueProperty().addListener((o, a, b) -> atualizarCards());
        filtroLocalizacao.valueProperty().addListener((o, a, b) -> atualizarCards());
        filtroEstado.valueProperty().addListener((o, a, b) -> atualizarCards());
        ordenarPor.valueProperty().addListener((o, a, b) -> atualizarCards());
        carregarDoacoes();
    }

    @FXML
    private void onInicioClick() {
        selecionarMenu(botaoInicio);
        carregarDoacoes();
    }

    @FXML
    private void onDoarClick() throws IOException {
        selecionarMenu(botaoDoar);
        ControladorDeCena.trocarCena("tela-cadastro-recurso.fxml");
    }

    @FXML
    private void onReceberClick() throws IOException {
        selecionarMenu(botaoReceber);
        carregarDoacoes();
        campoBusca.requestFocus();
    }

    private void carregarDoacoes() {
        try {
            doacoes = ControladorArquivoDoacao.lerDoacoes().stream()
                    .filter(d -> normalizar(d.status()).equals("disponivel")).toList();
            preencherFiltro(filtroCategoria, "Categoria", doacoes.stream().map(Doacao::categoria).toList());
            preencherFiltro(filtroLocalizacao, "Localização", doacoes.stream().map(Doacao::localizacao).toList());
            preencherFiltro(filtroEstado, "Estado do item", doacoes.stream().map(d -> estadoLegivel(d.estadoItem())).toList());
            atualizarCards();
        } catch (IOException e) {
            doacoes = List.of();
            cardsDoacoes.getChildren().clear();
            mensagemDoacoes.setText("Não foi possível carregar as doações. " + e.getMessage());
            mensagemDoacoes.setVisible(true);
            mensagemDoacoes.setManaged(true);
        }
    }

    private void preencherFiltro(ComboBox<String> filtro, String titulo, List<String> valores) {
        String anterior = filtro.getValue();
        filtro.getItems().setAll(titulo);
        filtro.getItems().addAll(valores.stream().distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList());
        filtro.setValue(anterior != null && filtro.getItems().contains(anterior) ? anterior : titulo);
    }

    private boolean corresponde(ComboBox<String> filtro, String valor) {
        return filtro.getValue() == null || filtro.getSelectionModel().getSelectedIndex() <= 0
                || filtro.getValue().equals(valor);
    }

    private void atualizarCards() {
        String busca = normalizar(campoBusca.getText());
        List<Doacao> resultado = new ArrayList<>(doacoes.stream()
                .filter(d -> normalizar(d.descricao() + " " + d.categoria() + " " + d.localizacao()).contains(busca))
                .filter(d -> corresponde(filtroCategoria, d.categoria()))
                .filter(d -> corresponde(filtroLocalizacao, d.localizacao()))
                .filter(d -> corresponde(filtroEstado, estadoLegivel(d.estadoItem()))).toList());
        String ordem = ordenarPor.getValue();
        if ("Mais recentes".equals(ordem)) Collections.reverse(resultado);
        if ("Categoria A–Z".equals(ordem)) resultado.sort(Comparator.comparing(Doacao::categoria, String.CASE_INSENSITIVE_ORDER));
        if ("Maior quantidade".equals(ordem)) resultado.sort(Comparator.comparingInt(Doacao::quantidade).reversed());
        cardsDoacoes.getChildren().clear();
        for (Doacao doacao : resultado) cardsDoacoes.getChildren().add(criarCard(doacao));
        mensagemDoacoes.setText(doacoes.isEmpty() ? "Ainda não há doações disponíveis. Que tal ser o primeiro a doar?"
                : "Nenhuma doação encontrada para essa busca.");
        mensagemDoacoes.setVisible(resultado.isEmpty());
        mensagemDoacoes.setManaged(resultado.isEmpty());
    }

    private Button criarCard(Doacao doacao) {
        StackPane foto = new StackPane(new Label("Sem foto"));
        foto.setMinSize(196, 145);
        foto.setPrefSize(196, 145);
        foto.setMaxSize(196, 145);
        foto.setStyle("-fx-background-color: #f5f7f8;");
        for (String caminho : doacao.fotos()) {
            try {
                Image imagem = new Image(Path.of(caminho).toUri().toString(), 196, 145, true, true);
                if (imagem.isError()) continue;
                ImageView view = new ImageView(imagem);
                view.setFitWidth(196);
                view.setFitHeight(145);
                view.setPreserveRatio(true);
                foto.getChildren().setAll(view);
                break;
            } catch (IllegalArgumentException e) { /* Usa a próxima foto ou a indicação Sem foto. */ }
        }
        Label titulo = new Label(doacao.descricao());
        titulo.setMaxWidth(196);
        titulo.setPrefHeight(22);
        titulo.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        Label disponivel = new Label("Disponível");
        disponivel.setAlignment(Pos.CENTER);
        disponivel.setMaxWidth(Double.MAX_VALUE);
        disponivel.setStyle("-fx-background-color: #a5dfbb; -fx-text-fill: #17672b; -fx-border-color: #74caff; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-weight: bold;");
        VBox conteudo = new VBox(6, foto, titulo, disponivel);
        conteudo.setAlignment(Pos.CENTER);
        Button card = new Button();
        card.setGraphic(conteudo);
        card.setAccessibleText(doacao.descricao() + ", disponível, " + doacao.localizacao());
        card.setTooltip(new Tooltip(doacao.descricao() + "\n" + doacao.localizacao()));
        card.setStyle("-fx-background-color: white; -fx-border-color: #74caff; -fx-padding: 10; -fx-cursor: hand;");
        card.setOnAction(event -> {
            Alert detalhes = new Alert(Alert.AlertType.INFORMATION);
            detalhes.setTitle("Doação disponível");
            detalhes.setHeaderText(doacao.categoria());
            detalhes.setContentText(doacao.descricao() + "\n\nQuantidade: " + doacao.quantidade()
                    + "\nEstado: " + estadoLegivel(doacao.estadoItem()) + "\nLocalização: " + doacao.localizacao()
                    + "\nEndereço: " + doacao.endereco() + "\nContato: " + doacao.contato());
            detalhes.showAndWait();
        });
        return card;
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    private static String estadoLegivel(String estado) {
        return switch (estado) {
            case "NOVO" -> "Novo";
            case "OTIMO" -> "Usado - ótimo estado";
            case "BOM" -> "Usado - bom estado";
            case "SINAIS_DE_USO" -> "Usado - com sinais de uso";
            default -> estado;
        };
    }

    private void selecionarMenu(Button botaoSelecionado) {
        botaoInicio.setStyle(ESTILO_MENU);
        botaoDoar.setStyle(ESTILO_MENU);
        botaoReceber.setStyle(ESTILO_MENU);
        iconeInicio.setEffect(null);
        iconeDoar.setEffect(null);
        iconeReceber.setEffect(null);

        botaoSelecionado.setStyle(ESTILO_MENU_SELECIONADO);

        if (botaoSelecionado == botaoInicio) {
            iconeInicio.setEffect(ICONE_BRANCO);
        } else if (botaoSelecionado == botaoDoar) {
            iconeDoar.setEffect(ICONE_BRANCO);
        } else if (botaoSelecionado == botaoReceber) {
            iconeReceber.setEffect(ICONE_BRANCO);
        }
    }
}
