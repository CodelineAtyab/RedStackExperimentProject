package com.server.desk_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DeskApiApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(DeskApiApplication.class, args);

		String[] beanNames = context.getBeanDefinitionNames();
		for (String beanName : beanNames) {
			System.out.println(beanName);
		}
		System.out.println("Profile bean found: " + context.containsBean("profile"));
	}

}