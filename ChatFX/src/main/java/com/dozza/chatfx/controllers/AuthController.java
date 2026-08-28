package com.dozza.chatfx.controllers;

import com.dozza.chatfx.App;
import com.dozza.chatfx.retrofit.UserRepository;
import com.dozza.chatfx.util.Constants;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.prefs.Preferences;

public class AuthController {
    @FXML
    public TextField loginTextField;

    @FXML
    public TextField passwordTextField;

    @FXML
    public void enterButton(ActionEvent actionEvent) {
        String login = this.loginTextField.getText();
        if (login.isEmpty()) {
            App.showAlert("Error", "Введите логин", Alert.AlertType.ERROR);
            return;
        }

        String password = this.passwordTextField.getText();
        if (password.isEmpty()) {
            App.showAlert("Error", "Введите пароль", Alert.AlertType.ERROR);
            return;
        }

        try {
            UserRepository userRepository = new UserRepository();
            String token = userRepository.login(login, password);

            Preferences preferences = Preferences.userNodeForPackage(App.class);
            preferences.put(Constants.PREFERENCE_LOGIN, login);
            preferences.put(Constants.PREFERENCE_TOKEN, token);

            App.openWindow("main.fxml", "Chat", null,true);
            App.closeWindow(actionEvent);
        } catch (IllegalArgumentException e) {
            App.showAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void regButton(ActionEvent actionEvent) {
        try {
            App.openWindowAndWait("registration.fxml", "Registration", null, false);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }
    }
}
