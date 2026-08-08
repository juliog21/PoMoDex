module com.pokedex.kantopokedex {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.desktop;
    requires org.json;
    requires javafx.media;

    opens com.pokedex.kantopokedex to javafx.fxml;
    exports com.pokedex.kantopokedex;
}