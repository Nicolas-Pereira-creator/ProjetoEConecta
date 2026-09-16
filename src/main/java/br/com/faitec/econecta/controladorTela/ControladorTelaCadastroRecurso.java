package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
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
    private final ArquivoFotosDoacao fotos = new ArquivoFotosDoacao();

    @FXML
    private Button botaoAdicionarFotos;

    @FXML
    private void initialize() {
        atualizarPrevia();
    }

    @FXML
    private void onAdicionarFotosClick() {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Adicionar fotos da doação");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Fotos JPG e PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
        List<File> selecionados = seletor.showOpenMultipleDialog(botaoAdicionarFotos.getScene().getWindow());
        if (selecionados != null) adicionarFotos(selecionados);
    }

    @FXML
    private void onFotosDragOver(DragEvent evento) {
        if (evento.getDragboard().hasFiles()) evento.acceptTransferModes(TransferMode.COPY);
        evento.consume();
    }

    @FXML
    private void onFotosDragDropped(DragEvent evento) {
        boolean salvo = evento.getDragboard().hasFiles() && adicionarFotos(evento.getDragboard().getFiles());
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
        alerta.setTitle("Fotos da doação");
        alerta.setHeaderText("Não foi possível carregar uma ou mais fotos");
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    @FXML
    private void onContinuarClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-endereco-recursos.fxml");
    }
}
