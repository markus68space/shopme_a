package org.mea.shopme.shop;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = { 
"org.mea.shopme",
"org.mea.shopme.core",
"org.mea.shopme.shop"
})
@EnableJpaRepositories(basePackages =  { 
"org.mea.shopme.core.user",
"org.mea.shopme.core.cart",
"org.mea.shopme.core.product"
})
@EntityScan(basePackages = "org.mea.shopme.core") 
@ComponentScan(basePackages = "org.mea.shopme")
public class ShopApplication {

	public static void main(String[] args) {
		
		SpringApplication.run(ShopApplication.class, args);
		
	}
	
}
