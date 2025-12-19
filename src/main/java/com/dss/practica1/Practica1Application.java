package com.dss.practica1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import com.dss.practica1.models.Product;
import com.dss.practica1.repository.ProductRepo;


@SpringBootApplication
public class Practica1Application {
	public static void main(String[] args) {
		SpringApplication.run(Practica1Application.class, args);
	}

	@Bean
	CommandLineRunner jpaSample(ProductRepo productRepo) {
		return (args) -> {
			// Para crear la base de datos al arranque.
			productRepo.save(new Product("Kind of Blue", 5.50));
			productRepo.save(new Product("A Love Supreme", 9.90));
			productRepo.save(new Product("Changes One", 5.20));
			productRepo.save(new Product("Changes Two", 5.20));
			productRepo.save(new Product("The Lounge Lizards", 3.50));
			productRepo.save(new Product("Texas Flood", 19.80));
		};
	}

}
