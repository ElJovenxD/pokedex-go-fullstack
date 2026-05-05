package com.eljovenxd.raidsapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RaidsApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(RaidsApiApplication.class, args);
	}

}
