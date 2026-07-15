package com.eleme.cart.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ynu.edu.entity.User;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/user/{userId}")
    User getUserById(@PathVariable("userId") Integer userId);

    @PostMapping("/user")
    User createUser(@RequestBody User user);

    @PutMapping("/user/{userId}")
    User updateUser(@PathVariable("userId") Integer userId, @RequestBody User user);

    @DeleteMapping("/user/{userId}")
    Map<String, Object> deleteUser(@PathVariable("userId") Integer userId);
}
