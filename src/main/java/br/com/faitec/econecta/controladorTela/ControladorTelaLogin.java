package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.cadastros.Usuario;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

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

        if (usuario.isBlank() || senha.isBlank()) {
            mostrarAviso("Preencha o usuário e a senha.");
            return;
        }

        List<Usuario> usuarios;
        try {
            usuarios = ControladorArquivoUsuario.lerUsuarios();
        } catch (IOException e) {
            mostrarAviso("Não foi possível ler o arquivo usuarios.txt. Verifique o arquivo e tente novamente.");
            return;
        }

        for (Usuario cadastrado : usuarios) {
            if (cadastrado.getNome().equals(usuario) && cadastrado.getSenha().equals(senha)) {
                try {
                    ControladorDeCena.trocarCena(ControladorTelaHomePage.FXML_PATH);
                } catch (IOException e) {
                    mostrarAviso("Não foi possível abrir a tela inicial.");
                }
                return;
            }
        }

        mostrarAviso("Usuário ou senha incorretos.");
        campoSenha.clear();
        campoSenha.requestFocus();
    }

    private void mostrarAviso(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Login EConecta");
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
