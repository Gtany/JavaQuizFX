module com.mycompany.javaquizfx {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.javaquizfx to javafx.fxml;
    exports com.mycompany.javaquizfx;
}
