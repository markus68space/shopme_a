package org.mea.shopme.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = { 
"org.mea.shopme",
"org.mea.shopme.core",
"org.mea.shopme.admin"
})
@EnableJpaRepositories(basePackages =  { 
"org.mea.shopme.core.user",
"org.mea.shopme.core.cart",
"org.mea.shopme.core.product"
})
@EntityScan(basePackages = "org.mea.shopme.core") 
@ComponentScan(basePackages = "org.mea.shopme")
public class AdminApplication {
	
	public static void main(String[] args) {
		
		SpringApplication.run(AdminApplication.class, args);
		
	}

}
