package org.maxars.service;

import org.maxars.model.Message;
import org.maxars.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService{
    private MessageRepository messageRepository;


    @Autowired
    public void setMessageRepository(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    public Message add(Message message) {
        return this.messageRepository.save(message);
    }

    @Override
    public List<Message> getAll() {
        return this.messageRepository.findAll();
    }
}
