package br.com.faitec.econecta.controlador;

import br.com.faitec.econecta.controladorTela.ControladorMenuLateral;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class ControladorDeCena {
    private static Stage stage;

    public static void setSceneStage(Stage stage) {
        ControladorDeCena.stage = stage;
    }

    public static void trocarCena(String fxmlPath) throws IOException {
        trocarCena(fxmlPath, controlador -> {});
    }

    public static <T> void trocarCena(String fxmlPath, Consumer<T> configurar) throws IOException {
        if (fxmlPath.startsWith("tela-admin-") && !br.com.faitec.econecta.apoio.SessaoUsuario.administrador()) {
            throw new IOException("Esta tela é exclusiva do administrador.");
        }
        FXMLLoader loader = new FXMLLoader(ControladorDeCena.class.getResource("/br/com/faitec/econecta/" + fxmlPath));
        Parent root = loader.load();
        configurar.accept(loader.getController());
        if (!fxmlPath.equals("tela-login.fxml") && !fxmlPath.equals("tela-cadastro-usuario.fxml")) {
            ControladorMenuLateral menu = (ControladorMenuLateral) loader.getNamespace().get("menuLateralController");
            // Novas telas também recebem o componente, mesmo sem um fx:include próprio.
            if (menu == null) {
                FXMLLoader menuLoader = new FXMLLoader(ControladorDeCena.class.getResource(
                        "/br/com/faitec/econecta/menu-lateral.fxml"));
                Parent lateral = menuLoader.load();
                BorderPane estrutura = new BorderPane(root);
                estrutura.setLeft(lateral);
                root = estrutura;
                menu = menuLoader.getController();
            }
            menu.selecionarTela(fxmlPath);
            BorderPane conteudoComPerfil = FXMLLoader.load(ControladorDeCena.class.getResource(
                    "/br/com/faitec/econecta/conteudo-com-perfil.fxml"));
            if (root instanceof BorderPane estrutura) {
                var conteudo = estrutura.getCenter();
                estrutura.setCenter(null);
                conteudoComPerfil.setCenter(conteudo);
                estrutura.setCenter(conteudoComPerfil);
            } else {
                conteudoComPerfil.setCenter(root);
                root = conteudoComPerfil;
            }
        }
        stage.setTitle("E-Conecta");
        stage.setScene(new Scene(root));
    }
}
