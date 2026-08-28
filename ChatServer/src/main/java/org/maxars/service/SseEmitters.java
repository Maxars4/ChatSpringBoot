package org.maxars.service;

import org.maxars.model.Message;
import org.maxars.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SseEmitters {
    private static final Logger logger = LoggerFactory.getLogger(SseEmitters.class);

    private Map<Long, CopyOnWriteArrayList<SseEmitter>> emitters = new HashMap<>();

    private MessageService messageService;

    private UserService userService;

    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    public void setMessageService(MessageService messageService) {
        this.messageService = messageService;
    }

    public SseEmitter add(SseEmitter emitter, long id) {
        CopyOnWriteArrayList<SseEmitter> list = this.emitters.getOrDefault(id, new CopyOnWriteArrayList<>());
        list.add(emitter);
        this.emitters.put(id, list);

        CopyOnWriteArrayList<SseEmitter> listForDelete = this.emitters.get(id);
        emitter.onCompletion(() -> {
            logger.info("Emitter completed: {}", emitter);
            listForDelete.remove(emitter);
        });
        emitter.onTimeout(() -> {
            logger.info("Emitter timed out: {}", emitter);
            emitter.complete();
            listForDelete.remove(emitter);
        });

        return emitter;
    }

    public boolean send(Message message, long id) {
        logger.info("Emitters current before deleting: {}", this.emitters);
        User user = this.userService.get(id);
        message.setUser(user);
        this.messageService.add(message);
        List<SseEmitter> failedEmitters = new CopyOnWriteArrayList<>();
        Set<Map.Entry<Long, CopyOnWriteArrayList<SseEmitter>>> entries = this.emitters.entrySet();

        for (var pair : entries) {
            pair.getValue().forEach(emitter -> {
                try {
                    emitter.send(message);
                } catch (Exception e) {
                    emitter.completeWithError(e);
                    failedEmitters.add(emitter);
                    logger.error("Emitter failed: {}", emitter, e);
                }

            });

            pair.getValue().removeAll(failedEmitters);

            if (pair.getValue().isEmpty()) {
                this.emitters.remove(pair.getKey());
            }
        }
        logger.info("Emitters current: {}", this.emitters);
        logger.info("Removed Emitters current: {}", failedEmitters);

        return true;
    }

    public List<User> getOnlineList() {
        List<User> res = new ArrayList<>();

        for (Long id : emitters.keySet()) {
            User user = this.userService.get(id);
            res.add(user);
        }

        return res;
    }
}
