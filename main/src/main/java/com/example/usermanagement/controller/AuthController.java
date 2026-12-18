package com.example.usermanagement.controller;

import com.example.usermanagement.dto.ApiResponse;
import com.example.usermanagement.dto.LoginRequest;
import com.example.usermanagement.dto.LoginResponse;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return userService.findByUsername(request.getUsername())
                .filter(user -> user.getPassword().equals(request.getPassword()))
                .filter(user -> user.getStatus() == 1)
                .map(user -> {
                    String token = Base64.getEncoder().encodeToString(
                            (user.getId() + ":" + UUID.randomUUID()).getBytes()
                    );
                    LoginResponse response = new LoginResponse(
                            token, user.getId(), user.getUsername(), user.getNickname()
                    );
                    return ApiResponse.success("登录成功", response);
                })
                .orElse(ApiResponse.error(401, "用户名或密码错误"));
    }
}
