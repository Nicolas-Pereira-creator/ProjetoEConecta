package br.com.faitec.econecta.viewscontroller;

import br.com.faitec.econecta.Controladores.ControladorDeCena;
import br.com.faitec.econecta.main.SistemaEConecta
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ControladorTelaLogin {
    public static final String FXML_PATH = "tela-login.fxml";

    private TextField campoUsuario;

    private PasswordField campoSenha;

    protected void onLoginClick() throws IOException {
        String usuario = campoUsuario.getText();
        String senha = campoSenha.getText();



    }

}