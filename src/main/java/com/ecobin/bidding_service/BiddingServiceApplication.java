
package com.ecobin.bidding_service;

import io.github.cdimascio.dotenv.Dotenv;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BiddingServiceApplication {

	@Value("${spring.mail.username}")
	private String mailUsername;

	@Value("${spring.mail.password}")
	private String mailPassword;

	public static void main(String[] args) {

		Dotenv dotenv = Dotenv.configure()
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(entry ->
				System.setProperty(entry.getKey(), entry.getValue())
		);

		SpringApplication.run(BiddingServiceApplication.class, args);
	}

	@PostConstruct
	public void checkMailConfiguration() {

		System.out.println("SMTP Username: " + mailUsername);

		System.out.println("SMTP Password Loaded: "
				+ (mailPassword != null && !mailPassword.isBlank()));

		System.out.println("SMTP Password Length: "
				+ (mailPassword == null ? 0 : mailPassword.length()));
	}
}
