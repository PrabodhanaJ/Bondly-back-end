package com.Bondly;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class BondlyApplication {

	public static void main(String[] args) {
		SpringApplication.run(BondlyApplication.class, args);
	}

}
