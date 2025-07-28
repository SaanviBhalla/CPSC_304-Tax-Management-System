package com.govtax.taxmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;


@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class TaxManagerApplication {
	public static void main(String[] args) {
		SpringApplication.run(TaxManagerApplication.class, args);
	}
}
