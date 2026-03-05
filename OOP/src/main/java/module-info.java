module desktopapps.demo {
    requires javafx.controls;
    requires javafx.fxml;


    opens desktopapps.demo to javafx.fxml;
    exports desktopapps.demo;
}