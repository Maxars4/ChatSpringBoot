module com.dozza.chatfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires lombok;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires okhttp.eventsource;
    requires java.prefs;
    requires okhttp3;
    requires retrofit2;
    requires retrofit2.converter.jackson;
    requires jjwt;


    opens com.dozza.chatfx to javafx.fxml;
    exports com.dozza.chatfx;
    exports com.dozza.chatfx.controllers to javafx.fxml;
    opens com.dozza.chatfx.controllers to javafx.fxml;
    exports com.dozza.chatfx.dto to com.fasterxml.jackson.databind;
    exports com.dozza.chatfx.model to com.fasterxml.jackson.databind;
}