package com.loo.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 用户服务启动类
 *
 * @author Loo
 */
@SpringBootApplication(scanBasePackages = "com.loo")
@MapperScan("com.loo.user.biz.mapper")
@EnableFeignClients(basePackages = "com.loo.api")
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
