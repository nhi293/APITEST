module com.apitester.fe {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires java.net.http;

    opens com.apitester.app to javafx.graphics;
    opens com.apitester.controller to javafx.fxml;
    opens com.apitester.model to com.fasterxml.jackson.databind;
    opens com.apitester.dto to com.fasterxml.jackson.databind;

    exports com.apitester.app;
}
