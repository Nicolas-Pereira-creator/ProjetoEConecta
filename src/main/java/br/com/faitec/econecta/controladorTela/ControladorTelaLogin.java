package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.cadastros.Usuario;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import br.com.faitec.econecta.manipulacaoArquivo.ArquivoPreferenciaLogin;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class ControladorTelaLogin {
    @FXML private javafx.scene.layout.StackPane areaLogin;
    @FXML private javafx.scene.layout.AnchorPane conteudoLogin;
    public static final String FXML_PATH = "tela-login.fxml";
    private final ArquivoPreferenciaLogin preferenciaLogin = new ArquivoPreferenciaLogin();

    @FXML
    private CheckBox lembrarDeMim;

    @FXML
    private void initialize() {
        var escala = javafx.beans.binding.Bindings.min(
                areaLogin.widthProperty().divide(807), areaLogin.heightProperty().divide(446));
        conteudoLogin.scaleXProperty().bind(escala);
        conteudoLogin.scaleYProperty().bind(escala);
        try {
            String usuario = preferenciaLogin.lerUsuario();
            if (!usuario.contains("@")) usuario = "";
            campoEmail.setText(usuario);
            lembrarDeMim.setSelected(!usuario.isBlank());
        } catch (IOException erro) {
            mostrarAviso("Não foi possível carregar o e-mail lembrado.");
        }
    }

    @FXML
    private void onLembrarDeMimClick() {
        if (!lembrarDeMim.isSelected()) {
            try {
                preferenciaLogin.esquecerUsuario();
            } catch (IOException erro) {
                lembrarDeMim.setSelected(true);
                mostrarAviso("Não foi possível apagar o e-mail lembrado. Tente novamente.");
            }
        }
    }

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private void onCadastroClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-usuario.fxml");
    }

    @FXML
    private void onLoginClick() throws IOException {
        String email = campoEmail.getText().trim();
        String senha = campoSenha.getText();

        if (email.isBlank() || senha.isBlank()) {
            mostrarAviso("Preencha o e-mail e a senha.");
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
            if (cadastrado.getEmail().trim().equalsIgnoreCase(email) && cadastrado.getSenha().equals(senha)) {
                br.com.faitec.econecta.apoio.SessaoUsuario.entrar(cadastrado);
                try {
                    if (lembrarDeMim.isSelected()) {
                        preferenciaLogin.salvarUsuario(cadastrado.getEmail().trim());
                    } else {
                        preferenciaLogin.esquecerUsuario();
                    }
                } catch (IOException erro) {
                    mostrarAviso("Login realizado, mas não foi possível salvar a preferência de lembrar o e-mail.");
                }
                try {
                    ControladorDeCena.trocarCena(br.com.faitec.econecta.apoio.SessaoUsuario.telaInicial());
                } catch (IOException e) {
                    mostrarAviso("Não foi possível abrir a tela inicial.");
                }
                return;
            }
        }

        mostrarAviso("E-mail ou senha incorretos.");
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
