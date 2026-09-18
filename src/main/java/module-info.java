module br.com.faitec.econecta {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.net.http;
    requires webcam.capture;

    opens br.com.faitec.econecta.controladorTela to javafx.fxml;

    exports br.com.faitec.econecta.apoio;
    exports br.com.faitec.econecta.cadastros;
    exports br.com.faitec.econecta.controlador;
    exports br.com.faitec.econecta.controladorTela;
    exports br.com.faitec.econecta.main;
    exports br.com.faitec.econecta.manipulacaoArquivo;
}
