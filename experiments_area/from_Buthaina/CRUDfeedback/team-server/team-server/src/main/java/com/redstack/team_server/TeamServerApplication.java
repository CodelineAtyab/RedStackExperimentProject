package com.redstack.team_server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class TeamServerApplication {

	public static void main(String[] args) {

		ConfigurableApplicationContext context =
				SpringApplication.run(TeamServerApplication.class, args);

		String[] beanNames = context.getBeanDefinitionNames();

		System.out.println("===== ALL SPRING BEANS =====");

		for (String beanName : beanNames) {
			System.out.println(beanName);
		}

		String[] controllerBeans =
				context.getBeanNamesForType(TeamController.class);

		System.out.println("===== MY CONTROLLER =====");

		if (controllerBeans.length > 0) {
			System.out.println("TeamController was found!");
			System.out.println("Bean name: " + controllerBeans[0]);
		} else {
			System.out.println("TeamController was NOT found!");
		}
	}
}
