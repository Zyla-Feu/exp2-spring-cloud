package com.eleme.user.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ynu.edu.entity.User;

@RestController
@RequestMapping("/user")
public class ProviderController {
    private final Map<Integer, User> users = new ConcurrentHashMap<>();

    @Value("${server.port}")
    private String serverPort;

    @GetMapping("/{userId}")
    public User getUserById(@PathVariable("userId") Integer userId) {
        User user = users.computeIfAbsent(userId, this::defaultUser);
        return withProvider(user, "GET");
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        Integer userId = user.getUserId() == null ? users.size() + 1 : user.getUserId();
        user.setUserId(userId);
        users.put(userId, copy(user));
        return withProvider(user, "POST");
    }

    @PutMapping("/{userId}")
    public User updateUser(@PathVariable("userId") Integer userId, @RequestBody User user) {
        user.setUserId(userId);
        users.put(userId, copy(user));
        return withProvider(user, "PUT");
    }

    @DeleteMapping("/{userId}")
    public Map<String, Object> deleteUser(@PathVariable("userId") Integer userId) {
        User removed = users.remove(userId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("operation", "DELETE");
        result.put("provider", "user-service:" + serverPort);
        result.put("deleted", removed != null);
        result.put("userId", userId);
        return result;
    }

    private User defaultUser(Integer userId) {
        return new User(userId, "user-" + userId, "123456");
    }

    private User withProvider(User source, String operation) {
        User user = copy(source);
        user.setUserName(operation + " " + source.getUserName() + " from user-service:" + serverPort);
        user.setUserPassword("served-by-" + serverPort);
        return user;
    }

    private User copy(User source) {
        return new User(source.getUserId(), source.getUserName(), source.getUserPassword());
    }
}
