package com.dozza.chatfx.controllers;

import com.dozza.chatfx.App;
import com.dozza.chatfx.model.Message;
import com.dozza.chatfx.model.User;
import com.dozza.chatfx.retrofit.MessageRepository;
import com.dozza.chatfx.retrofit.UserRepository;
import com.dozza.chatfx.util.Constants;
import com.dozza.chatfx.util.SimpleEventHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.EventSource;
import com.launchdarkly.eventsource.MessageEvent;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;

public class MainController implements CloseController {
    @FXML
    public ListView<Message> chatListView;

    private UserRepository userRepository;

    private MessageRepository messageRepository;

    private User user;

    private Preferences preferences = Preferences.userNodeForPackage(App.class);

    private ObjectMapper objectMapper = new ObjectMapper();

    {
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    private Thread connectionThread = new Thread(() -> {
        try {
            while (true) {
                String url = "http://localhost:8080/chat/" + user.getId();
                EventSource.Builder builder = new EventSource.Builder(new EventHandler() {
                    @Override
                    public void onOpen() throws Exception {
                        System.out.println("onOpen");
                    }

                    @Override
                    public void onClosed() throws Exception {
                        System.out.println("onClosed");
                    }

                    @Override
                    public void onMessage(String s, MessageEvent messageEvent) throws Exception {
                        Message message = objectMapper.readValue(messageEvent.getData(), Message.class);

                        Platform.runLater(() -> chatListView.getItems().add(message));
                    }

                    @Override
                    public void onComment(String s) throws Exception {
                        System.out.println("onComment");
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        System.out.println("onError: " + throwable);
                    }

                }, URI.create(url));

                try (EventSource eventSource = builder.build()) {
                    eventSource.start();

                    TimeUnit.MINUTES.sleep(1);
                }
            }
        } catch (InterruptedException ignored) {
        }
    });

    {
        this.connectionThread.setDaemon(true);
    }
    

    @FXML
    public void initialize() {
        try {
            this.userRepository = new UserRepository(preferences.get(Constants.PREFERENCE_TOKEN, null));
            this.messageRepository = new MessageRepository(preferences.get(Constants.PREFERENCE_TOKEN, null));
            this.user = this.userRepository.get();

            ObservableList<Message> data = FXCollections.observableArrayList(this.messageRepository.get());
            this.chatListView.setItems(data);
        } catch (IllegalArgumentException e) {
            App.showAlert("Error", e.getMessage(), Alert.AlertType.ERROR);
        } catch (IOException e) {
            App.showAlert("Error", "Ошибка обращения к серверу", Alert.AlertType.ERROR);
        }

        if (!this.connectionThread.isAlive()) {
            this.connectionThread.start();
        }
    }

    private javafx.event.EventHandler<WindowEvent> closeEventHandler = new javafx.event.EventHandler<WindowEvent>() {
        @Override
        public void handle(WindowEvent windowEvent) {
            connectionThread.interrupt();
        }
    };

    @Override
    public javafx.event.EventHandler<WindowEvent> getCloseEventHandler() {
        return closeEventHandler;
    }

    public void newMessageButton(ActionEvent actionEvent) throws IOException {
        App.openWindowAndWait("newMessage.fxml", "New message", user, false);
    }

    public void onlineUsersButton(ActionEvent actionEvent) throws IOException {
        App.openWindow("onlineUsers.fxml", "Online users", null, false);
    }

    public void exitButton(ActionEvent actionEvent) throws IOException {
        preferences.remove(Constants.PREFERENCE_TOKEN);
        preferences.remove(Constants.PREFERENCE_LOGIN);

        App.openWindow("auth.fxml", "Authorization", null, false);
        App.closeWindow(actionEvent);
    }
}
