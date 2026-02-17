package org.mea.shopme.admin.security;


import org.mea.shopme.admin.views.LoginView;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true) // Enables @RolesAllowed
public class SecurityConfig {
	
	/*
	 * REST API + REST login security
	 */
	@Bean
	@Order(1)
	public SecurityFilterChain restSecurity(HttpSecurity http ) throws Exception {
	
		http
		.securityMatcher(request -> {
			String path = request.getRequestURI();
			return path.startsWith("/api") || 
					path.equals("/loginTxt") || 
					path.equals("/loginRest");
		}
		);
		
		http
		.csrf(csrf -> csrf.disable());
		
		http
		.authorizeHttpRequests(auth ->  
			auth
				.requestMatchers(
					"/loginTxt",
					"/loginRest"
				)
				.permitAll()
			);
		
		http
		.authorizeHttpRequests(auth ->
				auth
					.requestMatchers(
							"/api/products"
							)
					.authenticated()
					);
		
		/* be carreful */
		/*
		http.authorizeHttpRequests(auth -> 
		auth .anyRequest().authenticated() );
		*/
		
		http
		.formLogin(form -> form
				//.loginPage("/login")
				.loginProcessingUrl("/loginTxt")
				.successHandler(loginSuccessHandler())
				.failureHandler((req, res, ex) -> res.sendError(401, "Bad credentials"))
				//.defaultSuccessUrl("/", true)
				//.failureUrl("/login?error")
				.permitAll()
		);
		
		http
        .logout(logout -> logout
        	.logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout")
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        );

		return http.build();
		   
	   }
	
	
	/*
	 * vaadin security
	 */
	@Bean
	@Order(2)
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
		.securityMatcher(request -> {
			String path = request.getRequestURI();
			return !path.startsWith("/api") && !path.startsWith("/loginTxt");
			
		}
		);
		
		http
		.authorizeHttpRequests(auth ->  
			auth
			.requestMatchers(
					"/VAADIN/**",
					"/frontend/**",
					"/loginTxt"
			)
			.permitAll()
		);
		
		http
		.authorizeHttpRequests(auth ->  
			auth
			.requestMatchers(
					"/cart/**",
					"/cartC/**",
					"/login/**",
					"/products/**",
					"/register/**"
			)
			.permitAll()
		);
		
		http
		.authorizeHttpRequests(auth ->  
			auth
			.requestMatchers(
					"/admin/product-editor/**",
					"/admin/products/**",
					"/images/**",
					"/admin/productsA/**"
			)
			.permitAll()
		);		
		
		/* Don't compile 
		http.authorizeHttpRequests(auth -> 
		auth .anyRequest().authenticated() );
		*/
		
		http
		.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
			configurer.loginView(LoginView.class);
		});
		
		return http.build();
	}
	
	
	@Bean 
	public PasswordEncoder passwordEncoder() { 
		return new BCryptPasswordEncoder(); 
	}
	
	
    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {
        return (request, response, authentication) -> {
            request.getSession().setAttribute("justLoggedIn", true);
            response.sendRedirect("/");
        };
    }
    
  
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    	
    	provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }
	
    
}
