package org.mea.shopme.core.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
	
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	
	public RegistrationService(
			UserRepository userRepository,
			RoleRepository roleRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		
	}
	
	public User register(
		String email,
		String rawPassword,
		String firstName,
		String lastName
		) {
		
		if ( userRepository.existsByEmail( email ) ) {
			throw new IllegalArgumentException("Email already register.");
		}
		
		User user = new User();
		user.setEmail(email);
		user.setEnabled(true);
		user.setFirstName(firstName);
		user.setLastName(lastName);
		user.setPassword(passwordEncoder.encode(rawPassword));
		
		// Assign default role user
		Role userRole = roleRepository.findByName("user");
		
		if ( userRole == null) {
			throw new IllegalStateException("Default role ROLE_user not found");
		}
		
		user.getRoles().add(userRole);
		
		return userRepository.save(user);
		
	}
	
}
