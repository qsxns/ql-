package com.campuseats.user.controller;

import com.campuseats.common.Result;
import com.campuseats.user.entity.User;
import com.campuseats.user.entity.UserAddress;
import com.campuseats.user.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户服务 Controller —— 对外暴露用户相关的 REST API
 * 路径统一以 /api/user 为前缀
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     * POST /api/user/register
     * 请求体: { username, password, nickname, phone, role }
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        User saved = userService.register(user);
        return Result.ok("注册成功", saved);
    }

    /**
     * 用户登录
     * POST /api/user/login
     * 请求体: { username, password }
     * 登录成功后返回的用户对象不包含密码字段
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());
        return Result.ok("登录成功", user);
    }

    /**
     * 根据用户ID查询用户详情
     * GET /api/user/{id}
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.ok(user);
    }

    /**
     * 添加收货地址
     * POST /api/user/address
     * 请求体: { userId, addressDetail, contactName, contactPhone, isDefault }
     */
    @PostMapping("/address")
    public Result<Void> addAddress(@RequestBody UserAddress address) {
        userService.addAddress(address);
        return Result.ok("添加成功", null);
    }

    /**
     * 查询用户所有收货地址
     * GET /api/user/address/{userId}
     */
    @GetMapping("/address/{userId}")
    public Result<java.util.List<UserAddress>> getAddresses(@PathVariable Long userId) {
        java.util.List<UserAddress> addresses = userService.getAddresses(userId);
        return Result.ok(addresses);
    }

    /**
     * 登录请求体 —— 简单的静态内部类, 仅用于接收 username + password
     */
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
