package org.maxars.model;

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

    private Boolean isOnline = false;
}
