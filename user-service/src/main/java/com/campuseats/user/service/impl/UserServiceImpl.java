package com.campuseats.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campuseats.common.exception.BusinessException;
import com.campuseats.user.entity.User;
import com.campuseats.user.entity.UserAddress;
import com.campuseats.user.mapper.UserAddressMapper;
import com.campuseats.user.mapper.UserMapper;
import com.campuseats.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户业务实现 —— 包含注册、登录、地址管理等核心逻辑
 * 使用 BCrypt 对密码进行不可逆加密, 确保密码不泄露
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserAddressMapper addressMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     * 1. 检查用户名是否已被占用 (数据库已设 UNIQUE 约束, 这里做前置友好提示)
     * 2. 使用 BCryptPasswordEncoder 对明文密码进行不可逆加密
     * 3. 保存用户记录并返回
     */
    @Override
    public User register(User user) {
        // Step 1: 校验用户名唯一性 —— 避免数据库抛 UNIQUE 约束异常, 给前端友好提示
        long count = userMapper.selectCount(
                new QueryWrapper<User>().eq("username", user.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在, 请更换后重试");
        }

        // Step 2: BCrypt 加密 —— 同一密码每次生成的密文不同, 有效防止彩虹表攻击
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Step 3: 保存到数据库, MyBatis-Plus 自动回填主键 ID
        userMapper.insert(user);
        return user;
    }

    /**
     * 用户登录
     * 1. 根据用户名从数据库查询用户记录
     * 2. 使用 BCryptPasswordEncoder.matches() 比对密码
     * 3. 登录成功返回用户信息 (密码字段已置空, 防止泄露)
     * 4. 用户名不存在或密码不匹配均抛出统一异常 "用户名或密码错误"
     */
    @Override
    public User login(String username, String password) {
        // Step 1: 按用户名查询 —— 用户名是登录唯一凭据
        User user = userMapper.selectOne(
                new QueryWrapper<User>().eq("username", username)
        );
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // Step 2: BCrypt 校验 —— matches(明文, 密文) 返回布尔值
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        // Step 3: 清除敏感信息 —— 密码绝不出现在返回的 User 对象中
        user.setPassword(null);
        return user;
    }

    /**
     * 根据主键ID查询用户
     */
    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    /**
     * 添加收货地址
     * 一个用户只能有一个默认地址: 若新地址 isDefault = 1, 则先把该用户其他地址的 isDefault 置为 0
     */
    @Override
    public void addAddress(UserAddress address) {
        // 如果要设默认地址, 先将该用户下所有已有地址的 is_default 置为 0
        // LambdaUpdateWrapper: 类型安全的条件更新构造器, 避免字段名拼写错误
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.update(null,
                    new LambdaUpdateWrapper<UserAddress>()
                            .eq(UserAddress::getUserId, address.getUserId())
                            .set(UserAddress::getIsDefault, 0)
            );
        }

        // 插入新地址记录
        addressMapper.insert(address);
    }

    /**
     * 查询用户的所有收货地址列表
     */
    @Override
    public List<UserAddress> getAddresses(Long userId) {
        // LambdaQueryWrapper: 类型安全的条件查询构造器
        return addressMapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
        );
    }
}
