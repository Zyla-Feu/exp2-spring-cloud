package com.eleme.cart.controller;

import com.eleme.cart.client.UserClient;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import ynu.edu.entity.User;

@RestController
@RequestMapping("/cart")
public class ConsumerController {
    private static final String USER_SERVICE_URL = "http://user-service/user";

    private final RestTemplate restTemplate;
    private final UserClient userClient;

    public ConsumerController(RestTemplate restTemplate, UserClient userClient) {
        this.restTemplate = restTemplate;
        this.userClient = userClient;
    }

    @GetMapping("/rest-template/get/{userId}")
    public User restTemplateGet(@PathVariable("userId") Integer userId) {
        return restTemplate.getForObject(USER_SERVICE_URL + "/{userId}", User.class, userId);
    }

    @PostMapping("/rest-template/post")
    public User restTemplatePost(@RequestBody User user) {
        return restTemplate.postForObject(USER_SERVICE_URL, user, User.class);
    }

    @PutMapping("/rest-template/put/{userId}")
    public User restTemplatePut(@PathVariable("userId") Integer userId, @RequestBody User user) {
        return restTemplate.exchange(
                USER_SERVICE_URL + "/{userId}",
                HttpMethod.PUT,
                new HttpEntity<>(user),
                User.class,
                userId
        ).getBody();
    }

    @DeleteMapping("/rest-template/delete/{userId}")
    public Map<String, Object> restTemplateDelete(@PathVariable("userId") Integer userId) {
        return restTemplate.exchange(
                USER_SERVICE_URL + "/{userId}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                Map.class,
                userId
        ).getBody();
    }

    @GetMapping("/rest-template/demo/{userId}")
    public Map<String, Object> restTemplateDemo(@PathVariable("userId") Integer userId) {
        User created = restTemplatePost(new User(userId, "rest-template-created-" + userId, "pwd"));
        User queried = restTemplateGet(userId);
        User updated = restTemplatePut(userId, new User(userId, "rest-template-updated-" + userId, "pwd2"));
        Map<String, Object> deleted = restTemplateDelete(userId);
        return demoResult("RestTemplate", created, queried, updated, deleted);
    }

    @GetMapping("/feign/get/{userId}")
    public User feignGet(@PathVariable("userId") Integer userId) {
        return userClient.getUserById(userId);
    }

    @PostMapping("/feign/post")
    public User feignPost(@RequestBody User user) {
        return userClient.createUser(user);
    }

    @PutMapping("/feign/put/{userId}")
    public User feignPut(@PathVariable("userId") Integer userId, @RequestBody User user) {
        return userClient.updateUser(userId, user);
    }

    @DeleteMapping("/feign/delete/{userId}")
    public Map<String, Object> feignDelete(@PathVariable("userId") Integer userId) {
        return userClient.deleteUser(userId);
    }

    @GetMapping("/feign/demo/{userId}")
    public Map<String, Object> feignDemo(@PathVariable("userId") Integer userId) {
        User created = feignPost(new User(userId, "feign-created-" + userId, "pwd"));
        User queried = feignGet(userId);
        User updated = feignPut(userId, new User(userId, "feign-updated-" + userId, "pwd2"));
        Map<String, Object> deleted = feignDelete(userId);
        return demoResult("OpenFeign", created, queried, updated, deleted);
    }

    @GetMapping("/loadbalancer/rest-template/{times}")
    public List<User> restTemplateLoadBalancer(@PathVariable("times") Integer times) {
        return repeatedCalls(times, this::restTemplateGet);
    }

    @GetMapping("/loadbalancer/feign/{times}")
    public List<User> feignLoadBalancer(@PathVariable("times") Integer times) {
        return repeatedCalls(times, this::feignGet);
    }

    private Map<String, Object> demoResult(
            String clientType,
            User created,
            User queried,
            User updated,
            Map<String, Object> deleted
    ) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("clientType", clientType);
        result.put("post", created);
        result.put("get", queried);
        result.put("put", updated);
        result.put("delete", deleted);
        return result;
    }

    private List<User> repeatedCalls(Integer times, UserCall userCall) {
        int count = times == null ? 6 : Math.max(1, Math.min(times, 20));
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            users.add(userCall.call(i));
        }
        return users;
    }

    @FunctionalInterface
    private interface UserCall {
        User call(Integer userId);
    }
}
