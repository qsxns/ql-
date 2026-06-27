package com.campuseats.rider;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 骑手微服务启动类
 * - @SpringBootApplication: 标识为Spring Boot应用
 * - @MapperScan: 扫描MyBatis-Plus的Mapper接口
 * - @ComponentScan: 同时扫描本模块和common模块的组件
 */
@SpringBootApplication
@MapperScan("com.campuseats.rider.mapper")
@ComponentScan({"com.campuseats.rider", "com.campuseats.common"})
public class RiderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RiderServiceApplication.class, args);
    }
}
