package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;

import java.io.IOException;

public class ControladorTelaCadastroEnderecoRecursos {

    @FXML
    private void onVoltarClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-recurso.fxml");
    }

    @FXML
    private void onContinuarClick() throws IOException {
        ControladorDeCena.trocarCena("tela-cadastro-recursos2.fxml");
    }
}
