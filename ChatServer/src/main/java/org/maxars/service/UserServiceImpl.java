package org.maxars.service;

import lombok.extern.slf4j.Slf4j;
import org.maxars.model.User;
import org.maxars.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class UserServiceImpl implements UserService{
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public void setPasswordEncoder(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User add(User user) {
        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            return this.userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }
    }

    @Override
    public User addHash(User user) {
        return this.userRepository.save(user);
    }

    @Override
    public List<User> getAll() {
        return this.userRepository.findAll();
    }

    @Override
    public User get(long id) {
        return this.userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователя с таким ID не существует"));
    }

    @Override
    public User get(String login) {
        return this.userRepository.findByLogin(login)
                .orElseThrow(() -> new IllegalArgumentException("Пользователя с таким логином не существует"));
    }
}
