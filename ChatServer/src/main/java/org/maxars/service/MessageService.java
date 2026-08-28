package org.maxars.service;

import org.maxars.model.Message;

import java.util.List;

public interface MessageService {
    Message add(Message message);

    List<Message> getAll();
}
