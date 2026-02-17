package org.mea.shopme.admin.test.user;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mea.shopme.core.user.Role;
import org.mea.shopme.core.user.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import org.mea.shopme.admin.test.user.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(CoreJpaTestConfig.class)
class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @DisplayName("Do roles exist ?")
    @Test
    void testRolesArePopulated() {
        List<Role> roles = roleRepository.findAll();

        Assertions.assertThat(roles)
                .isNotEmpty();
    }
    
    
    @DisplayName("roles user admin")
    @Test
    void testDefaultRolesExist() {
    	List<Role> roles = roleRepository.findAll();
    	
    	Assertions.assertThat(roles)
    		.extracting("name")
    		.containsExactlyInAnyOrder("user","admin")
    		.as("The roles table should contain exactly the default roles");
    		
    }
    
}

