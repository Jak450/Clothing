package com.software.clothing_advisor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
@ComponentScan(basePackages = "com.software")
@OpenAPIDefinition(
    info = @Info(
        title = "服装搭配推荐系统 API",
        version = "1.0",
        description = "服装搭配推荐系统的后端API接口文档"
    )
)
public class ClothingAdvisorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClothingAdvisorApplication.class, args);
	}

}
