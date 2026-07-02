package com.personal.controller;

import com.personal.common.Result;
import com.personal.entity.User;
import com.personal.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<User> getProfile() {
        User user = userService.getProfile();
        return Result.success(user);
    }

    @PutMapping
    public Result<User> updateProfile(@RequestBody User user) {
        User updated = userService.updateProfile(user);
        return Result.success(updated);
    }
}
