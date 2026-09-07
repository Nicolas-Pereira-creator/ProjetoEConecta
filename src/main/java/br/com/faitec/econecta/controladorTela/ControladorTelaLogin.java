package br.com.faitec.econecta.controladorTela;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ControladorTelaLogin {
    public static final String FXML_PATH = "tela-login.fxml";

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private void onLoginClick() {
        String usuario = campoUsuario.getText();
        String senha = campoSenha.getText();



    }

}
