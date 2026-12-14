package com.ayush.chessserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChessserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChessserverApplication.class, args);
	}
}
