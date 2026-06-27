package com.campuseats.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户微服务启动类
 * - @SpringBootApplication: 标识为 Spring Boot 应用入口
 * - @MapperScan: 指定 MyBatis Mapper 接口所在包, 自动生成代理并注入容器
 * - @ComponentScan: 同时扫描本服务包和 common 模块的包(如 GlobalExceptionHandler)
 */
@SpringBootApplication
@MapperScan("com.campuseats.user.mapper")
@ComponentScan({"com.campuseats.user", "com.campuseats.common"})
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
