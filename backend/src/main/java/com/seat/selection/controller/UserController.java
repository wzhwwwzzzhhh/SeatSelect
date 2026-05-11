package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.dto.PasswordChangeRequest;
import com.seat.selection.entity.User;
import com.seat.selection.service.UserService;
import com.seat.selection.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public Result<?> getProfile() {
        Integer userId = SecurityUtil.getCurrentUserId();
        return Result.success(userService.getCurrentUser(userId));
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User user) {
        Integer userId = SecurityUtil.getCurrentUserId();
        return Result.success(userService.updateProfile(userId, user));
    }

    @PutMapping("/password")
    public Result<?> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        Integer userId = SecurityUtil.getCurrentUserId();
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return Result.success();
    }
}
