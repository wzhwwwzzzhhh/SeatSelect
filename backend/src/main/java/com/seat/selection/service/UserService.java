package com.seat.selection.service;

import com.seat.selection.dto.LoginRequest;
import com.seat.selection.dto.RegisterRequest;
import com.seat.selection.entity.User;

import java.util.Map;

public interface UserService {
    Map<String, Object> login(LoginRequest request);

    User register(RegisterRequest request);

    User getCurrentUser(Integer userId);

    User updateProfile(Integer userId, User user);

    void changePassword(Integer userId, String oldPassword, String newPassword);

    void updateStatus(Integer userId, Integer status);
}
