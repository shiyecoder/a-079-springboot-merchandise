package com.peripheral;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 周边交易系统启动类
 * 基于Spring Boot的周边交易系统
 */
@SpringBootApplication
@MapperScan("com.peripheral.mapper")
public class PeripheralApplication {

    public static void main(String[] args) {
        SpringApplication.run(PeripheralApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  周边交易系统启动成功！");
        System.out.println("  后端地址: http://localhost:8080");
        System.out.println("===========================================");
    }
}
