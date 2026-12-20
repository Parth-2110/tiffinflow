package com.tiffinflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TiffinflowBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(TiffinflowBackendApplication.class, args);
	}

}
