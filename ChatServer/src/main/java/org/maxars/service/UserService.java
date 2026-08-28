package org.maxars.service;

import org.maxars.model.User;

import java.util.List;

public interface UserService {
    User add(User user);

    User addHash(User user);

    List<User> getAll();

    User get(long id);

    User get(String login);
}
