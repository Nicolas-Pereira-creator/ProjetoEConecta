package br.com.faitec.econecta.controlador;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ControladorDeCena {
    private static Stage stage;

    public static void setSceneStage(Stage stage) {
        ControladorDeCena.stage = stage;
    }

    public static void trocarCena(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(ControladorDeCena.class.getResource("/br/com/faitec/econecta/" + fxmlPath));
        Parent root = loader.load();
        stage.setTitle("E-Conecta");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setScene(new Scene(root));
        if ("tela-cadastro-usuario.fxml".equals(fxmlPath)) {
            stage.setMaximized(true);
        }
    }
}
