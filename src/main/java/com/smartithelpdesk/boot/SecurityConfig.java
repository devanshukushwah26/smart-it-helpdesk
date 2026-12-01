package com.smartithelpdesk.boot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.DispatcherType;

@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
	}

	@Bean
	UserDetailsService userDetailsService(UserAccountRepository repository) {
		return email -> {
			UserAccount account = repository.findByEmail(email)
					.orElseThrow(() -> new UsernameNotFoundException("Account not found"));

			return User.withUsername(account.getEmail()).password(account.getPasswordHash()).roles(account.getRole())
					.build();
		};
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(HttpMethod.GET, "/health").permitAll().requestMatchers(HttpMethod.GET, "/csrf")
				.hasAnyRole("EMPLOYEE", "ADMIN").requestMatchers(HttpMethod.GET, "/tickets/mine").hasRole("EMPLOYEE")
				.requestMatchers(HttpMethod.POST, "/tickets", "/tickets/*/reopen").hasRole("EMPLOYEE")
				// Admin updates par role check aur CSRF protection apply honge.
				.requestMatchers(HttpMethod.POST, "/admin/tickets/*/start", "/admin/tickets/*/resolve",
						"/admin/tickets/*/priority", "/admin/tickets/*/assign")
				.hasRole("ADMIN").requestMatchers(HttpMethod.GET, "/admin/tickets", "/health/db", "/tickets/summary")
				.hasRole("ADMIN").anyRequest().denyAll()).httpBasic(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		return http.build();
	}
}