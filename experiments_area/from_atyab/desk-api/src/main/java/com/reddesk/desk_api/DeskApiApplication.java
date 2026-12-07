package com.reddesk.desk_api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DeskApiApplication {

	private static final Logger log = LoggerFactory.getLogger(DeskApiApplication.class);

	public static void main(String[] args) {

		SpringApplication.run(DeskApiApplication.class, args);
		log.info("desk-api started and ready to accept requests");
	}

}
