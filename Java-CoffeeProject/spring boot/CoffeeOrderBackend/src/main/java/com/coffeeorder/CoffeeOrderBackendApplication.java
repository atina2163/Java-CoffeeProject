// Spring Boot 後端的啟動入口
package com.coffeeorder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 啟用 Spring Boot 自動設定，並掃描此套件及子套件中的元件
@SpringBootApplication
public class CoffeeOrderBackendApplication {

    // Java 程式的執行起點
    public static void main(String[] args) {

        // 啟動 Spring Boot 後端應用程式
        SpringApplication.run(CoffeeOrderBackendApplication.class, args);
    }

}