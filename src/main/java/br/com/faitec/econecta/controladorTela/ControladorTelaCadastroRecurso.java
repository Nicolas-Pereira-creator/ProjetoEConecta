package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.cadastros.RascunhoDoacao;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TextArea;
import javafx.fxml.FXML;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotosDoacao;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ControladorTelaCadastroRecurso {
    @FXML private javafx.scene.control.ComboBox<String> campoCategoria;
    @FXML private TextField campoQuantidade;
    @FXML private javafx.scene.control.ComboBox<String> campoStatus;
    @FXML private javafx.scene.control.ComboBox<br.com.faitec.econecta.cadastros.Doacao> doacoesPendentes;
    @FXML private VBox painelAprovacao;
    @FXML private javafx.scene.layout.GridPane etapasCadastro;
    @FXML private Label mensagemAprovacao, tituloFotos, tituloFotosAsterisco;
    @FXML private Button botaoContinuar;
    private boolean modoAprovacao;
    private br.com.faitec.econecta.cadastros.Doacao doacaoSelecionada;
    private int indiceFoto;

    public static void abrirAprovacao() throws IOException {
        if (!br.com.faitec.econecta.apoio.SessaoUsuario.administrador()) return;
        ControladorDeCena.<ControladorTelaCadastroRecurso>trocarCena("tela-cadastro-recurso.fxml",
                ControladorTelaCadastroRecurso::configurarAprovacao);
    }

    public void configurarAprovacao() {
        if (!br.com.faitec.econecta.apoio.SessaoUsuario.administrador()) return;
        modoAprovacao = true;
        etapasCadastro.setVisible(false);
        etapasCadastro.setManaged(false);
        painelAprovacao.setVisible(true);
        painelAprovacao.setManaged(true);
        for (TextField campo : List.of(campoQuantidade, campoEstadoEndereco,
                campoCidade, campoEndereco, campoContato, campoCep, campoRua, campoNumero,
                campoComplemento)) campo.setEditable(false);
        campoCategoria.setDisable(true);
        campoDescricao.setEditable(false);
        estadoItem.getToggles().forEach(t -> ((javafx.scene.Node)t).setDisable(true));
        campoStatus.getItems().setAll("Em análise", "Disponível", "Recusada");
        campoStatus.setDisable(false);
        campoStatus.setVisible(true);
        campoStatus.setManaged(true);
        botaoContinuar.setText("Salvar status");
        tituloFotos.setText("Fotos da doação");
        tituloFotosAsterisco.setVisible(false);
        tituloFotosAsterisco.setManaged(false);
        doacoesPendentes.setConverter(new javafx.util.StringConverter<>() {
            public String toString(br.com.faitec.econecta.cadastros.Doacao d) {
                return d == null ? "" : d.categoria() + " — " + d.descricao();
            }
            public br.com.faitec.econecta.cadastros.Doacao fromString(String s) { return null; }
        });
        doacoesPendentes.valueProperty().addListener((o, a, d) -> exibirDoacao(d));
        carregarPendentes();
    }

    private void carregarPendentes() {
        exibirDoacao(null);
        doacoesPendentes.getItems().clear();
        try {
            doacoesPendentes.getItems().setAll(br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao
                    .lerDoacoes().stream().filter(d -> "Em análise".equals(d.status())).toList());
            mensagemAprovacao.setText(doacoesPendentes.getItems().isEmpty() ? "Nenhuma doação em análise."
                    : "Confira os dados. Disponível publica a doação; Recusada mantém a doação fora da publicação.");
            doacoesPendentes.getSelectionModel().selectFirst();
        } catch (IOException e) { mensagemAprovacao.setText("Não foi possível carregar as doações."); mostrarErro(e.getMessage()); }
    }

    private void exibirDoacao(br.com.faitec.econecta.cadastros.Doacao d) {
        doacaoSelecionada = d;
        campoCategoria.setValue(d == null ? "" : d.categoria());
        campoQuantidade.setText(d == null ? "" : Integer.toString(d.quantidade()));
        campoDescricao.setText(d == null ? "" : d.descricao());
        campoEstadoEndereco.setText(d == null ? "" : d.estadoEndereco());
        campoCidade.setText(d == null ? "" : d.cidade());
        campoEndereco.setText(d == null ? "" : d.endereco());
        campoContato.setText(d == null ? "" : d.contato());
        campoCep.setText(d == null ? "" : "");
        campoRua.setText(d == null ? "" : d.endereco());
        campoNumero.setText("");
        campoComplemento.setText(d == null ? "" : d.contato());
        campoStatus.setValue(d == null ? null : d.status());
        campoStatus.setDisable(d == null);
        estadoItem.selectToggle(null);
        if (d != null) estadoItem.getToggles().stream().filter(t -> d.estadoItem().equals(t.getUserData()))
                .findFirst().ifPresent(estadoItem::selectToggle);
        botaoContinuar.setDisable(d == null);
        indiceFoto = 0;
        exibirFotoCadastrada();
    }

    private void exibirFotoCadastrada() {
        botaoAdicionarFotos.setGraphic(null);
        botaoAdicionarFotos.setText("Nenhuma foto disponível");
        if (doacaoSelecionada == null || doacaoSelecionada.fotos().isEmpty()) return;
        try {
            Image imagem = new Image(Path.of(doacaoSelecionada.fotos().get(indiceFoto)).toUri().toString(), 200, 100, true, true);
            ImageView foto = new ImageView(imagem);
            botaoAdicionarFotos.setText("");
            botaoAdicionarFotos.setGraphic(new VBox(4, foto, new Label(imagem.isError() ? "Foto indisponível — clique para próxima"
                    : (indiceFoto + 1) + " / " + doacaoSelecionada.fotos().size() + " — clique para próxima")));
        } catch (IllegalArgumentException e) { botaoAdicionarFotos.setText("Foto indisponível — clique para próxima"); }
    }

    private void salvarStatus() {
        if (doacaoSelecionada == null) return;
        String status = campoStatus.getValue();
        if (!"Disponível".equals(status) && !"Recusada".equals(status)) {
            mostrarErro("Selecione Disponível para aprovar ou Recusada para recusar.");
            return;
        }
        try {
            br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao.avaliarRecurso(
                    doacaoSelecionada.id(), "Disponível".equals(status));
            carregarPendentes();
            new Alert(Alert.AlertType.INFORMATION, "Status da doação atualizado para " + status + ".").showAndWait();
        } catch (IOException | IllegalArgumentException e) { mostrarErro(e.getMessage()); }
    }
    @FXML private TextField campoEstadoEndereco;
    @FXML private TextField campoCidade;
    @FXML private TextField campoEndereco;
    @FXML private TextField campoContato;
    @FXML private TextField campoCep;
    @FXML private TextField campoRua;
    @FXML private TextField campoNumero;
    @FXML private TextField campoComplemento;
    @FXML private TextArea campoDescricao;
    @FXML private ToggleGroup estadoItem;
    private final ArquivoFotosDoacao fotos = new ArquivoFotosDoacao();
    private final HttpClient clienteHttp = HttpClient.newHttpClient();
    private String ultimoCepConsultado = "";

    @FXML
    private Button botaoAdicionarFotos;

    @FXML
    private void initialize() {
        var dados = RascunhoDoacao.atual;
        campoCategoria.getItems().setAll(br.com.faitec.econecta.apoio.CategoriasDoacao.OPCOES);
        configurarFormatacaoCampos();
        campoCategoria.setValue(campoCategoria.getItems().contains(dados.categoria) ? dados.categoria : null);
        campoQuantidade.setText(dados.quantidade);
        campoDescricao.setText(dados.descricao);
        campoStatus.getItems().setAll("Em análise");
        campoStatus.setValue(dados.status);
        campoStatus.setDisable(true);
        campoStatus.setVisible(false);
        campoStatus.setManaged(false);
        campoEstadoEndereco.setText(dados.estadoEndereco);
        campoCidade.setText(dados.cidade);
        campoEndereco.setText(dados.endereco);
        campoContato.setText(dados.contato);
        campoCep.setText(dados.cep);
        campoRua.setText(dados.rua.isBlank() ? dados.endereco : dados.rua);
        campoNumero.setText(dados.numero);
        campoComplemento.setText(dados.complemento);
        estadoItem.getToggles().stream().filter(t -> dados.estadoItem.equals(t.getUserData()))
                .findFirst().ifPresent(estadoItem::selectToggle);
        atualizarPrevia();
    }

    private void configurarFormatacaoCampos() {
        aceitarSomenteNumeros(campoQuantidade, 5);
        aceitarSomenteNumeros(campoCep, 8);
        aceitarSomenteNumeros(campoNumero, 6);
        campoCep.focusedProperty().addListener((obs, antigo, focado) -> {
            if (!focado) buscarCep();
        });
        campoCep.setOnAction(evento -> buscarCep());
        campoCep.textProperty().addListener((obs, antigo, novo) -> {
            if (novo != null && novo.length() == 8) buscarCep();
        });
    }

    private void aceitarSomenteNumeros(TextField campo, int limite) {
        campo.setTextFormatter(new TextFormatter<>(alteracao -> {
            String textoNovo = alteracao.getControlNewText();
            return textoNovo.matches("\\d{0," + limite + "}") ? alteracao : null;
        }));
    }

    private void buscarCep() {
        String cep = campoCep.getText().trim();
        if (cep.length() != 8 || cep.equals(ultimoCepConsultado)) return;
        ultimoCepConsultado = cep;
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create("https://viacep.com.br/ws/" + cep + "/json/"))
                .GET()
                .build();
        clienteHttp.sendAsync(requisicao, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenAccept(resposta -> Platform.runLater(() -> preencherEnderecoPorCep(resposta)))
                .exceptionally(erro -> {
                    Platform.runLater(() -> mostrarErro("Não foi possível buscar o CEP agora."));
                    return null;
                });
    }

    private void preencherEnderecoPorCep(String resposta) {
        if (resposta.contains("\"erro\"")) {
            mostrarErro("CEP não encontrado.");
            return;
        }
        String rua = valorJson(resposta, "logradouro");
        String cidade = valorJson(resposta, "localidade");
        String uf = valorJson(resposta, "uf");
        if (!rua.isBlank()) campoRua.setText(rua);
        if (!cidade.isBlank()) campoCidade.setText(cidade);
        if (!uf.isBlank()) campoEstadoEndereco.setText(uf);
    }

    private String valorJson(String json, String campo) {
        Matcher matcher = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return matcher.find() ? matcher.group(1) : "";
    }

    @FXML
    private void onAdicionarFotosClick() {
        if (modoAprovacao) {
            if (doacaoSelecionada != null && !doacaoSelecionada.fotos().isEmpty()) {
                indiceFoto = (indiceFoto + 1) % doacaoSelecionada.fotos().size();
                exibirFotoCadastrada();
            }
            return;
        }
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Adicionar fotos da doação");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Fotos JPG e PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        List<File> selecionados = seletor.showOpenMultipleDialog(botaoAdicionarFotos.getScene().getWindow());
        if (selecionados != null) adicionarFotos(selecionados);
    }

    @FXML
    private void onFotosDragOver(DragEvent evento) {
        if (!modoAprovacao && evento.getDragboard().hasFiles()) evento.acceptTransferModes(TransferMode.COPY);
        evento.consume();
    }

    @FXML
    private void onFotosDragDropped(DragEvent evento) {
        boolean salvo = !modoAprovacao && evento.getDragboard().hasFiles() && adicionarFotos(evento.getDragboard().getFiles());
        evento.setDropCompleted(salvo);
        evento.consume();
    }

    private boolean adicionarFotos(List<File> arquivos) {
        boolean salvo = false;
        StringBuilder erros = new StringBuilder();
        for (File arquivo : arquivos) {
            try {
                fotos.adicionar(arquivo.toPath());
                salvo = true;
            } catch (IOException erro) {
                erros.append(arquivo.getName()).append(": ").append(erro.getMessage()).append("\n");
            }
        }
        atualizarPrevia();
        if (!erros.isEmpty()) mostrarErro(erros.toString());
        return salvo;
    }

    private void atualizarPrevia() {
        try {
            List<Path> arquivos = fotos.listar();
            if (arquivos.isEmpty()) return;
            HBox miniaturas = new HBox(8);
            miniaturas.setAlignment(Pos.CENTER);
            for (Path arquivo : arquivos.stream().limit(4).toList()) {
                ImageView miniatura = new ImageView(new Image(arquivo.toUri().toString(), 76, 64, true, true));
                miniatura.setFitWidth(76);
                miniatura.setFitHeight(64);
                miniatura.setPreserveRatio(true);
                miniaturas.getChildren().add(miniatura);
            }
            Label legenda = new Label(arquivos.size() + " foto(s) salva(s) — clique para adicionar mais");
            legenda.setStyle("-fx-font-size: 12px; -fx-text-fill: #3266ff;");
            VBox previa = new VBox(5, miniaturas, legenda);
            previa.setAlignment(Pos.CENTER);
            previa.setMaxHeight(VBox.USE_PREF_SIZE);
            previa.setMouseTransparent(true);
            botaoAdicionarFotos.setGraphic(previa);
        } catch (IOException erro) {
            mostrarErro("Não foi possível carregar as fotos: " + erro.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Cadastro de doação");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    @FXML
    private void onContinuarClick() throws IOException {
        if (modoAprovacao) { salvarStatus(); return; }
        var dados = RascunhoDoacao.atual;
        dados.categoria = campoCategoria.getValue() == null ? "" : campoCategoria.getValue();
        dados.quantidade = campoQuantidade.getText().trim();
        dados.descricao = campoDescricao.getText().trim();
        dados.estadoItem = estadoItem.getSelectedToggle() == null ? "" : estadoItem.getSelectedToggle().getUserData().toString();
        dados.status = "Em análise";
        dados.cep = campoCep.getText().trim();
        dados.rua = campoRua.getText().trim();
        dados.numero = campoNumero.getText().trim();
        dados.complemento = campoComplemento.getText().trim();
        dados.estadoEndereco = campoEstadoEndereco.getText().trim();
        dados.cidade = campoCidade.getText().trim();
        dados.endereco = dados.montarEndereco();
        dados.contato = "";
        try {
            dados.validar();
            if (fotos.listar().isEmpty()) {
                throw new IllegalArgumentException("Adicione pelo menos uma foto da doação.");
            }
            ControladorDeCena.trocarCena("tela-cadastro-recursos2.fxml");
        } catch (IllegalArgumentException | IOException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    @FXML
    private void onCancelarClick() throws IOException {
        RascunhoDoacao.atual = new RascunhoDoacao();
        try {
            for (Path foto : fotos.listar()) fotos.remover(foto);
        } catch (IOException erro) {
            mostrarErro("Não foi possível limpar as fotos do rascunho: " + erro.getMessage());
        }
        ControladorDeCena.trocarCena("tela-homepage.fxml");
    }

    @FXML
    private void onInicioClick() throws IOException {
        ControladorDeCena.trocarCena("tela-homepage.fxml");
    }
    @FXML
    private void onMinhasDoacoesClick() throws IOException {
        ControladorDeCena.trocarCena("tela-minhas-doacoes.fxml");
    }
}
