package com.dozza.chatfx.model;

import lombok.*;

@NoArgsConstructor
@RequiredArgsConstructor
@AllArgsConstructor
@Data
public class User {
    private long id;

    @NonNull
    private String name;

    @NonNull
    private String login;

    @NonNull
    private String password;

    private String hash;

    @Override
    public String toString() {
        return name;
    }
}
