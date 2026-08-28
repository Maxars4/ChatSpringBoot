package com.dozza.chatfx;

import com.dozza.chatfx.controllers.CloseController;
import com.dozza.chatfx.controllers.ControllerData;
import com.dozza.chatfx.controllers.MainController;
import com.dozza.chatfx.util.Constants;
import javafx.application.Application;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.util.prefs.Preferences;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Preferences preferences = Preferences.userNodeForPackage(App.class);
        String fxml = "";
        if (preferences.get(Constants.PREFERENCE_TOKEN, null) != null) {
            fxml = "main.fxml";
            stage.setTitle("Chat");
        }
        else {
            fxml = "auth.fxml";
            stage.setTitle("Authorization");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    public static void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static <T> Stage getStage(String name, String title, T data, boolean close) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(name));

        Stage stage = new Stage(StageStyle.DECORATED);
        stage.setScene(
                new Scene(loader.load())
        );

        stage.setTitle(title);

        if (data != null) {
            ControllerData<T> controller = loader.getController();
            controller.initData(data);
        }

        if (close) {
            CloseController mainController = loader.getController();
            stage.setOnCloseRequest(mainController.getCloseEventHandler());
        }

        return stage;
    }

    public static <T> Stage openWindow(String name, String title, T data, boolean close) throws IOException {
        Stage stage = getStage(name, title, data, close);
        stage.show();
        return stage;
    }

    public static <T> Stage openWindowAndWait(String name, String title, T data, boolean close) throws IOException {
        Stage stage = getStage(name, title, data, close);
        stage.showAndWait();
        return stage;
    }

    public static void closeWindow(Event event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}