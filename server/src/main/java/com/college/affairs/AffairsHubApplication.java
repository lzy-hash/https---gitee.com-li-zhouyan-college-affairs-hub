package com.college.affairs;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.college.affairs.mapper")
@EnableAsync
public class AffairsHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(AffairsHubApplication.class, args);
        System.out.println("""
            
            ╔══════════════════════════════════════════════════════════╗
            ║                                                          ║
            ║     高校行政事务中心管理系统 - 启动成功                   ║
            ║                                                          ║
            ║     Swagger文档: http://localhost:8080/api/swagger-ui    ║
            ║     API文档:     http://localhost:8080/api/v3/api-docs   ║
            ║                                                          ║
            ╚══════════════════════════════════════════════════════════╝
            """);
    }
}
