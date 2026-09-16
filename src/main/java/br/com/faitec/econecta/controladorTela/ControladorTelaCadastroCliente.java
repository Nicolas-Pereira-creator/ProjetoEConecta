package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotoPerfil;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

public class ControladorTelaCadastroCliente {
    @FXML private TextField nomeCliente;
    @FXML private TextField emailCliente;
    @FXML private TextField telefoneCliente;
    @FXML private TextField cpfCliente;
    @FXML private PasswordField senhaUsuario;
    @FXML private ToggleGroup tipoPessoa;
    @FXML private Button botaoFotoPerfil;
    @FXML private StackPane areaCadastro;
    @FXML private VBox conteudoCadastro;
    private byte[] fotoPerfil;
    private Node ilustraFoto;

    @FXML
    private void initialize() {
        var escala = Bindings.max(0.1, Bindings.min(
                areaCadastro.widthProperty().subtract(32).divide(628),
                areaCadastro.heightProperty().subtract(32).divide(360)));
        conteudoCadastro.scaleXProperty().bind(escala);
        conteudoCadastro.scaleYProperty().bind(escala);
        ilustraFoto = botaoFotoPerfil.getGraphic();
    }

    @FXML
    private void onFotoPerfilClick() {
        ChoiceDialog<String> escolha = new ChoiceDialog<>("Escolher arquivo", "Escolher arquivo", "Tirar foto com a câmera", "Remover foto");
        escolha.initOwner(botaoFotoPerfil.getScene().getWindow());
        escolha.setTitle("Foto de perfil");
        escolha.setHeaderText("Como deseja adicionar sua foto?");
        escolha.setContentText("Opção:");
        escolha.showAndWait().ifPresent(opcao -> {
            if ("Tirar foto com a câmera".equals(opcao)) {
                CapturaFotoCamera.abrir(botaoFotoPerfil.getScene().getWindow()).ifPresent(this::atualizarFoto);
            } else if ("Remover foto".equals(opcao)) {
                fotoPerfil = null;
                botaoFotoPerfil.setGraphic(ilustraFoto);
            } else {
                FileChooser seletor = new FileChooser();
                seletor.setTitle("Escolher foto de perfil");
                seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fotos JPG e PNG", "*.jpg", "*.jpeg", "*.png", "*.JPG", "*.JPEG", "*.PNG"));
                File arquivo = seletor.showOpenDialog(botaoFotoPerfil.getScene().getWindow());
                if (arquivo != null) {
                    try {
                        atualizarFoto(ArquivoFotoPerfil.lerFoto(arquivo.toPath()));
                    } catch (IOException erro) {
                        mostrarMensagem(Alert.AlertType.WARNING, erro.getMessage());
                    }
                }
            }
        });
    }

    private void atualizarFoto(byte[] foto) {
        fotoPerfil = foto;
        ImageView previa = new ImageView(new Image(new ByteArrayInputStream(foto), 108, 100, true, true));
        previa.setFitWidth(108);
        previa.setFitHeight(100);
        previa.setPreserveRatio(true);
        Label legenda = new Label("Alterar foto");
        legenda.setStyle("-fx-font-size: 10px;");
        VBox conteudo = new VBox(4, previa, legenda);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setMouseTransparent(true);
        botaoFotoPerfil.setGraphic(conteudo);
    }

    @FXML
    private void onCadastrarClick() {
        if (tipoPessoa.getSelectedToggle() == null) {
            mostrarMensagem(Alert.AlertType.WARNING, "Selecione Pessoa Física ou Instituição.");
            return;
        }
        try {
            ControladorArquivoUsuario.salvarUsuario(
                    nomeCliente.getText().trim(), emailCliente.getText().trim(),
                    telefoneCliente.getText().trim(), cpfCliente.getText().trim(),
                    senhaUsuario.getText(), tipoPessoa.getSelectedToggle().getUserData().toString(), "usercomum");
        } catch (IllegalArgumentException e) {
            mostrarMensagem(Alert.AlertType.WARNING, e.getMessage());
            return;
        } catch (IOException e) {
            mostrarMensagem(Alert.AlertType.ERROR, "Não foi possível salvar o usuário. Verifique o arquivo usuarios.txt.");
            return;
        }

        if (fotoPerfil != null) {
            try {
                ArquivoFotoPerfil.salvar(cpfCliente.getText().trim(), fotoPerfil);
            } catch (IOException | IllegalArgumentException erro) {
                mostrarMensagem(Alert.AlertType.WARNING, "O usuário foi cadastrado, mas não foi possível salvar a foto: " + erro.getMessage());
            }
        }
        fotoPerfil = null;
        botaoFotoPerfil.setGraphic(ilustraFoto);
        nomeCliente.clear();
        emailCliente.clear();
        telefoneCliente.clear();
        cpfCliente.clear();
        senhaUsuario.clear();
        mostrarMensagem(Alert.AlertType.INFORMATION, "Usuário cadastrado com sucesso!");
        voltarParaLogin();
    }

    @FXML
    private void onCancelarClick() {
        voltarParaLogin();
    }

    private void voltarParaLogin() {
        try {
            ControladorDeCena.trocarCena(ControladorTelaLogin.FXML_PATH);
        } catch (IOException e) {
            mostrarMensagem(Alert.AlertType.ERROR, "Não foi possível abrir a tela de login.");
        }
    }

    private void mostrarMensagem(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Cadastro EConecta");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
