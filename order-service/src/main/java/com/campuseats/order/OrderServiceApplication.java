package com.campuseats.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 订单服务启动类
 *
 * @MapperScan — 扫描MyBatis-Plus的Mapper接口
 * @EnableFeignClients — 开启Feign声明式调用, 让order-service可以像调本地方法一样调用user-service/merchant-service/rider-service
 * @ComponentScan — 扫描本模块和common模块的组件(如GlobalExceptionHandler)
 */
@SpringBootApplication
@MapperScan("com.campuseats.order.mapper")
@EnableFeignClients("com.campuseats.order.feign")
@ComponentScan({"com.campuseats.order", "com.campuseats.common"})
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
