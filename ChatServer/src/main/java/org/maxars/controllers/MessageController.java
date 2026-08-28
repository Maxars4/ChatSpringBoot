package org.maxars.controllers;

import org.maxars.dto.ResponseResult;
import org.maxars.model.Message;
import org.maxars.model.User;
import org.maxars.service.MessageService;
import org.maxars.service.SseEmitters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class MessageController {
    private MessageService messageService;

    private SseEmitters sseEmitters;

    @Autowired
    public void setMessageService(MessageService messageService) {
        this.messageService = messageService;
    }

    @Autowired
    public void setSseEmitters(SseEmitters sseEmitters) {
        this.sseEmitters = sseEmitters;
    }

    @PostMapping(path = "/message/{id}")
    public ResponseEntity<ResponseResult<Boolean>> send(@RequestBody Message message, @PathVariable long id) {
        return new ResponseEntity<>(new ResponseResult<>(null, this.sseEmitters.send(message, id)), HttpStatus.OK);
    }

    @GetMapping(path = "/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter addEmitter(@PathVariable long id) {
        return this.sseEmitters.add(new SseEmitter(60000L), id);
    }

    @GetMapping(path = "/online")
    public ResponseEntity<ResponseResult<List<User>>> getOnlineUsers() {
        List<User> res = this.sseEmitters.getOnlineList();

        return new ResponseEntity<>(new ResponseResult<>(null, res), HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<ResponseResult<List<Message>>> get() {
        List<Message> res = this.messageService.getAll();

        return new ResponseEntity<>(new ResponseResult<>(null, res), HttpStatus.OK);
    }
}
