package com.enerjy.PayLoadService;

import org.springframework.boot.SpringApplication;

public class TestPayLoadServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(PayLoadServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
