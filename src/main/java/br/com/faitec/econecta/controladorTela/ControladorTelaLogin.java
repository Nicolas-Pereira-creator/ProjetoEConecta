package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class ControladorTelaLogin {
    public static final String FXML_PATH = "tela-login.fxml";

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private void onCadastroClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-usuario.fxml");
    }

    @FXML
    private void onLoginClick() throws IOException {
        String usuario = campoUsuario.getText();
        String senha = campoSenha.getText();

        ControladorDeCena.trocarCena(ControladorTelaHomePage.FXML_PATH);
    }
}
