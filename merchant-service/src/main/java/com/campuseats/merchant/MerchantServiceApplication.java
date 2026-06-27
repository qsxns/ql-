package com.campuseats.merchant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 商家服务启动类
 * - MapperScan: 扫描 MyBatis Mapper 接口
 * - ComponentScan: 同时扫描本模块和 common 公共模块的组件
 */
@SpringBootApplication
@MapperScan("com.campuseats.merchant.mapper")
@ComponentScan({"com.campuseats.merchant", "com.campuseats.common"})
public class MerchantServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MerchantServiceApplication.class, args);
    }
}
