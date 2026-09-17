package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.cadastros.RascunhoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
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
    @FXML private Label textoCategoria;
    @FXML private Label textoQuantidade;
    @FXML private Label textoEstado;
    @FXML private Label textoDescricao;
    @FXML private Label textoLocalizacao;
    @FXML private Label textoStatus;
    @FXML private Label textoContato;
    @FXML private Button botaoContinuar;

    @FXML
    private void onCadastrarClick() {
        try {
            ControladorArquivoDoacao.salvarDoacao(
                    RascunhoDoacao.atual);
        } catch (IllegalArgumentException | IOException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível cadastrar a doação: " + erro.getMessage()).showAndWait();
            return;
        }
        botaoContinuar.setDisable(true);
        botaoRemoverFoto.setDisable(true);
        try {
            ArquivoFotosDoacao arquivoFotos = new ArquivoFotosDoacao();
            for (Path foto : fotos) arquivoFotos.remover(foto);
        } catch (IOException erro) {
            new Alert(Alert.AlertType.WARNING, "A doação foi salva, mas algumas fotos permaneceram no rascunho.").showAndWait();
        }
        RascunhoDoacao.atual = new RascunhoDoacao();
        new Alert(Alert.AlertType.INFORMATION, "Doação enviada para análise! Ela será publicada após a aprovação de um administrador.").showAndWait();
        try {
            ControladorDeCena.trocarCena("tela-homepage.fxml");
        } catch (IOException erro) {
            new Alert(Alert.AlertType.ERROR, "A doação foi salva, mas não foi possível abrir a tela inicial.").showAndWait();
        }
    }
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
        var dados = RascunhoDoacao.atual;
        textoCategoria.setText(dados.categoria);
        textoQuantidade.setText(dados.quantidade);
        textoEstado.setText(switch (dados.estadoItem) {
            case "NOVO" -> "Novo";
            case "OTIMO" -> "Usado - ótimo estado";
            case "SINAIS_DE_USO" -> "Usado - com sinais de uso";
            case "BOM" -> "Usado - bom estado";
            default -> dados.estadoItem;
        });
        textoDescricao.setText(dados.descricao);
        textoLocalizacao.setText((dados.endereco.isBlank() ? "" : dados.endereco + " - ")
                + dados.cidade + " / " + dados.estadoEndereco);
        textoStatus.setText(dados.status);
        textoContato.setText(dados.contato.isBlank() ? "Não informado" : dados.contato);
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
        ControladorDeCena.trocarCena("tela-cadastro-recurso.fxml");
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
