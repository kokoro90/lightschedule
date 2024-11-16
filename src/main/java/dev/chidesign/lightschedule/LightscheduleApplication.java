package dev.chidesign.lightschedule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LightscheduleApplication {

	public static void main(String[] args) {
		SpringApplication.run(LightscheduleApplication.class, args);
	}

}
