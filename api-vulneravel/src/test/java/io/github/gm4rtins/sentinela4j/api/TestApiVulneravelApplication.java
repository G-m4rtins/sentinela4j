package io.github.gm4rtins.sentinela4j.api;

import org.springframework.boot.SpringApplication;

public class TestApiVulneravelApplication {

	public static void main(String[] args) {
		SpringApplication.from(ApiVulneravelApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
