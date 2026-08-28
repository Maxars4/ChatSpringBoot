package com.dozza.chatfx.controllers;

import com.dozza.chatfx.App;
import com.dozza.chatfx.model.Message;
import com.dozza.chatfx.model.User;
import com.dozza.chatfx.retrofit.MessageRepository;
import com.dozza.chatfx.util.Constants;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.io.IOException;
import java.util.prefs.Preferences;

public class NewMessageController implements ControllerData<User> {
    @FXML
    public TextArea messageTextArea;

    private MessageRepository messageRepository;

    private User user;

    @Override
    public void initData(User data) {
        Preferences preferences = Preferences.userNodeForPackage(App.class);
        this.messageRepository = new MessageRepository(preferences.get(Constants.PREFERENCE_TOKEN, null));
        this.user = data;
    }

    @FXML
    public void sendButton(ActionEvent actionEvent) {
        String text = this.messageTextArea.getText();
        if (text.isEmpty()) {
            App.showAlert("Error", "Введите текст сообщения", Alert.AlertType.ERROR);
            return;
        }

        Message message = new Message(text);
        try {
            this.messageRepository.send(message, this.user.getId());
        } catch (IllegalArgumentException e) {
            App.showAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }

        App.closeWindow(actionEvent);
    }


}
