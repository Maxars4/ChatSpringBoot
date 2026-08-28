package com.dozza.chatfx.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
@NoArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor
@Data
public class Message {
    private long id;

    @NonNull
    private String text;

    @JsonFormat(pattern = "dd.MM.yyyy HH:mm:ss", shape = JsonFormat.Shape.STRING)
    private LocalDateTime localDateTime = LocalDateTime.now();

    private User user;

    @Override
    public String toString() {
        return text + " (" + localDateTime + ", " + user.getName() + ')';
    }
}
