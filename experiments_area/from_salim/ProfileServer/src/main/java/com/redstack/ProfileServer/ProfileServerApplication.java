package com.redstack.ProfileServer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Arrays;

@SpringBootApplication
public class ProfileServerApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(ProfileServerApplication.class, args);

        String[] beanNames = context.getBeanDefinitionNames();
        Arrays.sort(beanNames);

        boolean profileControllerFound = false;

        for (String beanName : beanNames) {
            System.out.println(beanName);

            Class<?> beanType = context.getType(beanName);
            if (beanType != null && beanType.equals(ProfileController.class)) {
                profileControllerFound = true;
            }
        }

        System.out.println(
                "ProfileController bean found: " + profileControllerFound
        );
    }
}