package com.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.app")
@EnableDiscoveryClient
public class CentreFormationApplication {

	public static void main(String[] args) {
		SpringApplication.run(CentreFormationApplication.class, args);
	}

}
