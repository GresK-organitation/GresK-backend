package com.gresk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.modulith.Modulithic;

@SpringBootApplication
@Modulithic(systemName = "GresK", sharedModules = "shared")
@EnableFeignClients(basePackages = "com.gresk")
public class GreskBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(GreskBackendApplication.class, args);
	}

}
