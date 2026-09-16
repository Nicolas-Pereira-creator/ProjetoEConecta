package br.com.faitec.econecta.main;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.controladorTela.ControladorTelaLogin;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class SistemaEConecta extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        ControladorDeCena.setSceneStage(stage);
        ControladorDeCena.trocarCena(ControladorTelaLogin.FXML_PATH);
        stage.setMinWidth(1366);
        stage.setMinHeight(768);
        stage.setMaxWidth(1920);
        stage.setMaxHeight(1080);
        stage.setWidth(1366);
        stage.setHeight(768);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
