package com.dozza.chatfx.controllers;

import javafx.event.EventHandler;
import javafx.stage.WindowEvent;

public interface CloseController {

    EventHandler<WindowEvent> getCloseEventHandler();
}
