package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {
	
	
	
	
	@Bean
	public OpenAPI customOpenAPI() {
		 return new OpenAPI()
	                .info(new Info()
	                        .title("Blog App API")
	                        .description("API documentation for Blog Application")
	                        .version("1.0.0"))
	                // ✅ JWT Security Add
	                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
	                .components(new io.swagger.v3.oas.models.Components()
	                        .addSecuritySchemes("Bearer Authentication",
	                                new SecurityScheme()
	                                        .name("Authorization")
	                                        .type(SecurityScheme.Type.HTTP)
	                                        .scheme("bearer")
	                                        .bearerFormat("JWT")
	                        )
	                );

	}

}
