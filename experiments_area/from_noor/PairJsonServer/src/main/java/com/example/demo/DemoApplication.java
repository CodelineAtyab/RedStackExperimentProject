package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {

		ConfigurableApplicationContext context =
				SpringApplication.run(DemoApplication.class, args);

		String[] beanNames = context.getBeanDefinitionNames();

		for (String beanName : beanNames) {
			System.out.println(beanName);
		}

		if (context.containsBean("profileController")) {
			System.out.println("ProfileController bean found");
		}
	}
}