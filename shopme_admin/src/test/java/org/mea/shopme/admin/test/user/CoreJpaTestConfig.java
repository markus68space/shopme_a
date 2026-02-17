package org.mea.shopme.admin.test.user;


import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "org.mea.shopme.core")
@EntityScan(basePackages = "org.mea.shopme.core")
public class CoreJpaTestConfig {
}

