package org.mea.shopme.core.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ShopmeUserDetailsService implements UserDetailsService {

	@Autowired
	private final UserRepository userRepository;
	
	public ShopmeUserDetailsService(UserRepository userRepository)
	{
		this.userRepository = userRepository;
	}
	
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		
		if ( user == null ) {
			throw new UsernameNotFoundException("No user found with email : " + email);
		}
		return new ShopmeUserDetails(user);
	}

}
