package com.personal.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.entity.User;
import com.personal.mapper.UserMapper;
import com.personal.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getProfile() {
        User user = baseMapper.selectById(1L);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }

    @Override
    public User updateProfile(User user) {
        user.setId(1L);
        baseMapper.updateById(user);
        return user;
    }
}