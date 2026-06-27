package com.campuseats.user.service;

import com.campuseats.user.entity.User;
import com.campuseats.user.entity.UserAddress;

import java.util.List;

/**
 * 用户业务接口 —— 定义用户相关的核心操作
 */
public interface UserService {

    /**
     * 用户注册: 校验用户名唯一性 + BCrypt加密密码后保存
     */
    User register(User user);

    /**
     * 用户登录: 查询用户名 + 校验BCrypt密码
     */
    User login(String username, String password);

    /**
     * 根据ID查询用户信息
     */
    User getUserById(Long id);

    /**
     * 添加收货地址: 若设为默认则先清除其他默认地址
     */
    void addAddress(UserAddress address);

    /**
     * 查询用户所有收货地址
     */
    List<UserAddress> getAddresses(Long userId);
}
