package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotosDoacao;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ControladorTelaRevisaoRecurso {
    private List<Path> fotos = List.of();
    private int indiceFoto;

    @FXML private ImageView imagemRecurso;
    @FXML private Label mensagemFoto;
    @FXML private Label contadorFotos;
    @FXML private HBox navegacaoFotos;
    @FXML private Button botaoRemoverFoto;

    @FXML
    private void onRemoverFotoClick() {
        if (fotos.isEmpty()) return;
        try {
            new ArquivoFotosDoacao().remover(fotos.get(indiceFoto));
            var restantes = new java.util.ArrayList<>(fotos);
            restantes.remove(indiceFoto);
            fotos = restantes;
            indiceFoto = Math.max(0, Math.min(indiceFoto, fotos.size() - 1));
            atualizarFoto();
        } catch (IOException erro) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Fotos da doação");
            alerta.setHeaderText("Não foi possível remover a foto");
            alerta.setContentText(erro.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void initialize() {
        try {
            fotos = new ArquivoFotosDoacao().listar();
            atualizarFoto();
        } catch (IOException erro) {
            mensagemFoto.setText("Não foi possível carregar as fotos.");
            mensagemFoto.setVisible(true);
        }
    }

    @FXML
    private void onFotoAnteriorClick() {
        if (fotos.isEmpty()) return;
        indiceFoto = (indiceFoto + fotos.size() - 1) % fotos.size();
        atualizarFoto();
    }

    @FXML
    private void onProximaFotoClick() {
        if (fotos.isEmpty()) return;
        indiceFoto = (indiceFoto + 1) % fotos.size();
        atualizarFoto();
    }

    private void atualizarFoto() {
        botaoRemoverFoto.setVisible(!fotos.isEmpty());
        botaoRemoverFoto.setManaged(!fotos.isEmpty());
        boolean variasFotos = fotos.size() > 1;
        navegacaoFotos.setVisible(variasFotos);
        navegacaoFotos.setManaged(variasFotos);
        mensagemFoto.setVisible(fotos.isEmpty());
        if (fotos.isEmpty()) {
            contadorFotos.setText("");
            imagemRecurso.setImage(null);
            mensagemFoto.setText("Nenhuma foto adicionada");
            return;
        }
        Image imagem = new Image(fotos.get(indiceFoto).toUri().toString(), 312, 408, true, true);
        imagemRecurso.setImage(imagem);
        contadorFotos.setText((indiceFoto + 1) + " / " + fotos.size());
        imagemRecurso.setAccessibleText("Foto " + (indiceFoto + 1) + " de " + fotos.size());
        if (imagem.isError()) {
            mensagemFoto.setText("Não foi possível abrir esta foto.");
            mensagemFoto.setVisible(true);
        }
    }

    @FXML
    private void onVoltarClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-endereco-recursos.fxml");
    }
}
