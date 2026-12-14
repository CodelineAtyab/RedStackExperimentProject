
package com.example.DTO;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "Feedback Portal API",
				version = "1.0.0",
				description = "API documentation for the Feedback Portal"
		)
)
public class RestControllersApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestControllersApplication.class, args);
	}

}
