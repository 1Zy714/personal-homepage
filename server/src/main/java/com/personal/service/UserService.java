package com.personal.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.personal.entity.User;

public interface UserService extends IService<User> {
    User getProfile();
    User updateProfile(User user);
}