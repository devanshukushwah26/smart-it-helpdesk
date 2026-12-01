package com.smartithelpdesk.boot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class BrowserSecurityConfig {

	@Bean
	@Order(1)
	public SecurityFilterChain browserSecurityFilterChain(HttpSecurity http) throws Exception {
		// Browser CSRF token ko dedicated HttpOnly cookie mein rakho.
		CookieCsrfTokenRepository browserTokens = new CookieCsrfTokenRepository();
		browserTokens.setCookieName("HELPDESKBOOTCSRF");
		browserTokens.setCookieCustomizer(cookie -> cookie.httpOnly(true).sameSite("Lax"));

		http.securityMatcher("/app", "/app/**", "/login", "/logout", "/register", "/default-ui.css")
				.authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.GET, "/default-ui.css", "/register")
						.permitAll().requestMatchers(HttpMethod.POST, "/register").permitAll()
						// Admin dashboard aur uske ticket actions dono ADMIN role maangte hain.
						.requestMatchers("/app/admin", "/app/admin/**").hasRole("ADMIN")
						.requestMatchers("/app/employee", "/app/employee/**").hasRole("EMPLOYEE").anyRequest()
						.authenticated())
				.csrf(csrf -> csrf.csrfTokenRepository(browserTokens))
				.formLogin(form -> form.defaultSuccessUrl("/app", true).permitAll())
				.logout(logout -> logout.logoutSuccessUrl("/login").permitAll());

		return http.build();
	}
}