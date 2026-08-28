package com.dozza.chatfx.controllers;

import com.dozza.chatfx.App;
import com.dozza.chatfx.model.User;
import com.dozza.chatfx.retrofit.UserRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegistrationController {
    @FXML
    public TextField loginTextField;

    @FXML
    public TextField passwordTextField;

    @FXML
    public TextField nameTextField;

    @FXML
    public void regButton(ActionEvent actionEvent) {
        String name = this.nameTextField.getText();
        if (name.isEmpty()) {
            App.showAlert("Error", "Введите имя", Alert.AlertType.ERROR);
            return;
        }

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
            User user = new User(name, login, password);
            userRepository.add(user);

            App.showAlert("Info", "Регистрация успешна", Alert.AlertType.INFORMATION);
            App.closeWindow(actionEvent);
        } catch (IllegalArgumentException e) {
            App.showAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }
    }
}
