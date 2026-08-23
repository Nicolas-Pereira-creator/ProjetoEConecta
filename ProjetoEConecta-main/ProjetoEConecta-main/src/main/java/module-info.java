module br.com.faitec.econecta {
    requires javafx.controls;
    requires javafx.fxml;


    opens br.com.faitec.econecta to javafx.fxml;
    exports br.com.faitec.econecta;
}