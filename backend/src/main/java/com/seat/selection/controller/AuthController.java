package com.seat.selection.controller;

import com.seat.selection.common.Result;
import com.seat.selection.dto.LoginRequest;
import com.seat.selection.dto.RegisterRequest;
import com.seat.selection.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterRequest request) {
        return Result.created(userService.register(request));
    }
}
