package com.company.manage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.company.manage.mapper")
public class CompanyManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyManageApplication.class, args);
    }
}
