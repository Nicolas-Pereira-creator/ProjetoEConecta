package br.com.faitec.econecta.controladorTela;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.io.IOException;

public class ControladorTermoResponsabilidade {
    private boolean aceito;
    private Stage janela;

    public static boolean solicitarAceite(Window responsavel) throws IOException {
        FXMLLoader loader = new FXMLLoader(ControladorTermoResponsabilidade.class.getResource(
                "/br/com/faitec/econecta/termo-responsabilidade.fxml"));
        Scene cena = new Scene(loader.load());
        ControladorTermoResponsabilidade controlador = loader.getController();
        Stage janela = new Stage();
        controlador.janela = janela;
        janela.initOwner(responsavel);
        janela.initModality(Modality.WINDOW_MODAL);
        janela.setTitle("Termo de Responsabilidade — Econecta");
        janela.setScene(cena);
        janela.setMinWidth(620);
        janela.setMinHeight(440);
        if (responsavel != null) {
            janela.setWidth(responsavel.getWidth());
            janela.setHeight(responsavel.getHeight());
            janela.setX(responsavel.getX());
            janela.setY(responsavel.getY());
            if (responsavel instanceof Stage palco) {
                janela.setMaximized(palco.isMaximized());
            }
        }
        janela.showAndWait();
        return controlador.aceito;
    }

    @FXML private void onAceitarClick() {
        aceito = true;
        janela.close();
    }
}
