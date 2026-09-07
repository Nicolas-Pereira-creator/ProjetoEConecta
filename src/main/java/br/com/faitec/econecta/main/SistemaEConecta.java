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
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
