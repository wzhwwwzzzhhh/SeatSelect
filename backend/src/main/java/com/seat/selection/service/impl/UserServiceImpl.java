package com.seat.selection.service.impl;

import com.seat.selection.common.StatusCode;
import com.seat.selection.dto.LoginRequest;
import com.seat.selection.dto.RegisterRequest;
import com.seat.selection.entity.User;
import com.seat.selection.mapper.UserMapper;
import com.seat.selection.service.UserService;
import com.seat.selection.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Map<String, Object> login(LoginRequest request) {
        String credential = request.getUsername();
        User user = userMapper.findByUsername(credential);
        if (user == null) {
            user = userMapper.findByPhone(credential);
        }
        if (user == null) {
            throw new BusinessException(StatusCode.PASSWORD_ERROR, "账号或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(StatusCode.USER_DISABLED, "账号已被禁用");
        }
        if (user.getBanUntil() != null && user.getBanUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException(StatusCode.USER_BANNED, "账号因违约被限制，解封时间：" + user.getBanUntil());
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(StatusCode.PASSWORD_ERROR, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        return result;
    }

    @Override
    public User register(RegisterRequest request) {
        User existing = userMapper.findByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException(StatusCode.USER_EXIST, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setRole(0);
        userMapper.insert(user);
        return user;
    }

    @Override
    public User getCurrentUser(Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    @Override
    public User updateProfile(Integer userId, User user) {
        user.setId(userId);
        userMapper.update(user);
        return userMapper.findById(userId);
    }

    @Override
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(StatusCode.NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(StatusCode.PASSWORD_ERROR, "原密码错误");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
    }

    @Override
    public void updateStatus(Integer userId, Integer status) {
        userMapper.updateStatus(userId, status);
    }
}
