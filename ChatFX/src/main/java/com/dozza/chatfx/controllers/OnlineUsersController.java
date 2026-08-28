package com.dozza.chatfx.controllers;

import com.dozza.chatfx.App;
import com.dozza.chatfx.model.User;
import com.dozza.chatfx.retrofit.MessageRepository;
import com.dozza.chatfx.retrofit.UserRepository;
import com.dozza.chatfx.util.Constants;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

public class OnlineUsersController  {
    @FXML
    public ListView<User> onlineUsersListView;

    private MessageRepository messageRepository;

    @FXML
    public void initialize() {
        try {
            Preferences preferences = Preferences.userNodeForPackage(App.class);
            this.messageRepository = new MessageRepository(preferences.get(Constants.PREFERENCE_TOKEN, null));

            List<User> list = this.messageRepository.getOnlineUsers();
            ObservableList<User> data = FXCollections.observableArrayList(list);
            this.onlineUsersListView.setItems(data);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }
    }
}
