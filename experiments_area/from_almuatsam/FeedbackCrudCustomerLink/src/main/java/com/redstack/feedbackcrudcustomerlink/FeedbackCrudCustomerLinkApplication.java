package com.redstack.feedbackcrudcustomerlink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@OpenAPIDefinition(
		security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(
		name = "basicAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "basic")
@SpringBootApplication
public class FeedbackCrudCustomerLinkApplication {

	public static void main(String[] args) {
		SpringApplication.run(FeedbackCrudCustomerLinkApplication.class, args);
	}

}
