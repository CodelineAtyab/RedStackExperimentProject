
package com.Server.ProfileServer;

import com.Server.ProfileServer.Controller.ProfileController;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ProfileServerApplication {

	public static void main(String[] args) {

		ConfigurableApplicationContext context =
				SpringApplication.run(ProfileServerApplication.class, args);

		String[] beans = context.getBeanDefinitionNames();

		boolean found = false;

		for (String bean : beans) {

			System.out.println(bean);

			if (ProfileController.class.equals(context.getType(bean))) {
				found = true;
			}
		}

		System.out.println("ProfileController found: " + found);
	}
}
