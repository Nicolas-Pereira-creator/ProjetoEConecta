package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;

import java.io.IOException;

public class ControladorTelaHomePage {
    public static final String FXML_PATH = "tela-homepage.fxml";

    private static final String ESTILO_MENU =
            "-fx-background-color: transparent; -fx-text-fill: #333333; -fx-font-size: 18px; -fx-font-weight: bold;";

    private static final String ESTILO_MENU_SELECIONADO =
            "-fx-background-color: #0784E8; -fx-background-radius: 28; -fx-text-fill: #ffffff; -fx-font-size: 18px; -fx-font-weight: bold;";

    private static final ColorAdjust ICONE_BRANCO = new ColorAdjust(0, -1, 1, 0);

    @FXML
    private Button botaoInicio;

    @FXML
    private Button botaoDoar;

    @FXML
    private Button botaoReceber;

    @FXML
    private ImageView iconeInicio;

    @FXML
    private ImageView iconeDoar;

    @FXML
    private ImageView iconeReceber;

    @FXML
    private void initialize() {
        selecionarMenu(botaoInicio);
    }

    @FXML
    private void onInicioClick() {
        selecionarMenu(botaoInicio);
    }

    @FXML
    private void onDoarClick() throws IOException {
        selecionarMenu(botaoDoar);
        ControladorDeCena.trocarCena("tela-cadastro-recurso.fxml");
    }

    @FXML
    private void onReceberClick() throws IOException {
        selecionarMenu(botaoReceber);
        ControladorDeCena.trocarCena("tela-principal-RecursosDisponiveis.fxml");
    }

    private void selecionarMenu(Button botaoSelecionado) {
        botaoInicio.setStyle(ESTILO_MENU);
        botaoDoar.setStyle(ESTILO_MENU);
        botaoReceber.setStyle(ESTILO_MENU);
        iconeInicio.setEffect(null);
        iconeDoar.setEffect(null);
        iconeReceber.setEffect(null);

        botaoSelecionado.setStyle(ESTILO_MENU_SELECIONADO);

        if (botaoSelecionado == botaoInicio) {
            iconeInicio.setEffect(ICONE_BRANCO);
        } else if (botaoSelecionado == botaoDoar) {
            iconeDoar.setEffect(ICONE_BRANCO);
        } else if (botaoSelecionado == botaoReceber) {
            iconeReceber.setEffect(ICONE_BRANCO);
        }
    }
}
