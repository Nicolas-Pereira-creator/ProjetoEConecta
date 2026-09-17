package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.cadastros.RascunhoDoacao;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TextArea;
import javafx.fxml.FXML;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotosDoacao;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ControladorTelaCadastroRecurso {
    @FXML private TextField campoCategoria;
    @FXML private TextField campoQuantidade;
    @FXML private javafx.scene.control.ComboBox<String> campoStatus;
    @FXML private javafx.scene.control.ComboBox<br.com.faitec.econecta.cadastros.Doacao> doacoesPendentes;
    @FXML private VBox painelAprovacao;
    @FXML private javafx.scene.layout.GridPane etapasCadastro;
    @FXML private Label mensagemAprovacao, tituloFotos;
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
        for (TextField campo : List.of(campoCategoria, campoQuantidade, campoEstadoEndereco,
                campoCidade, campoEndereco, campoContato)) campo.setEditable(false);
        campoDescricao.setEditable(false);
        estadoItem.getToggles().forEach(t -> ((javafx.scene.Node)t).setDisable(true));
        campoStatus.getItems().setAll("Em análise", "Disponível", "Recusada");
        campoStatus.setDisable(false);
        botaoContinuar.setText("Salvar status");
        tituloFotos.setText("Fotos da doação");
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
        campoCategoria.setText(d == null ? "" : d.categoria());
        campoQuantidade.setText(d == null ? "" : Integer.toString(d.quantidade()));
        campoDescricao.setText(d == null ? "" : d.descricao());
        campoEstadoEndereco.setText(d == null ? "" : d.estadoEndereco());
        campoCidade.setText(d == null ? "" : d.cidade());
        campoEndereco.setText(d == null ? "" : d.endereco());
        campoContato.setText(d == null ? "" : d.contato());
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
    @FXML private TextArea campoDescricao;
    @FXML private ToggleGroup estadoItem;
    private final ArquivoFotosDoacao fotos = new ArquivoFotosDoacao();

    @FXML
    private Button botaoAdicionarFotos;

    @FXML
    private void initialize() {
        var dados = RascunhoDoacao.atual;
        campoCategoria.setText(dados.categoria);
        campoQuantidade.setText(dados.quantidade);
        campoDescricao.setText(dados.descricao);
        campoStatus.getItems().setAll("Em análise");
        campoStatus.setValue(dados.status);
        campoStatus.setDisable(true);
        campoEstadoEndereco.setText(dados.estadoEndereco);
        campoCidade.setText(dados.cidade);
        campoEndereco.setText(dados.endereco);
        campoContato.setText(dados.contato);
        estadoItem.getToggles().stream().filter(t -> dados.estadoItem.equals(t.getUserData()))
                .findFirst().ifPresent(estadoItem::selectToggle);
        atualizarPrevia();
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
        dados.categoria = campoCategoria.getText().trim();
        dados.quantidade = campoQuantidade.getText().trim();
        dados.descricao = campoDescricao.getText().trim();
        dados.estadoItem = estadoItem.getSelectedToggle() == null ? "" : estadoItem.getSelectedToggle().getUserData().toString();
        dados.status = "Em análise";
        dados.estadoEndereco = campoEstadoEndereco.getText().trim();
        dados.cidade = campoCidade.getText().trim();
        dados.endereco = campoEndereco.getText().trim();
        dados.contato = campoContato.getText().trim();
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
    private void onInicioClick() throws IOException {
        ControladorDeCena.trocarCena("tela-homepage.fxml");
    }
    @FXML
    private void onMinhasDoacoesClick() throws IOException {
        ControladorDeCena.trocarCena("tela-minhas-doacoes.fxml");
    }
}
