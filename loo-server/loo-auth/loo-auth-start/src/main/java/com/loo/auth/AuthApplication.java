package com.loo.auth;

import com.mybatisflex.core.mybatis.FlexConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 认证服务启动类
 *
 * @author loo-cloud
 * @since 2024-01-01
 */
@SpringBootApplication(scanBasePackages = {"com.loo.auth", "com.loo.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.loo.api")
@MapperScan("com.loo.auth.biz.mapper")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
