package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import java.io.IOException;

public class ControladorTelaCadastroCliente {
    @FXML private TextField nomeCliente;
    @FXML private TextField emailCliente;
    @FXML private TextField telefoneCliente;
    @FXML private TextField cpfCliente;
    @FXML private PasswordField senhaUsuario;
    @FXML private ToggleGroup tipoPessoa;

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
