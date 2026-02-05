package com.contact.calculator.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final UserDetailsService userDetailsService;

	@Value("${app.security.h2-console-enabled:false}")
	private boolean h2ConsoleEnabled;

	@Bean
	public static PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager() {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
		authProvider.setUserDetailsService(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder());
		return new ProviderManager(authProvider);
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
			.ignoringRequestMatchers(new AntPathRequestMatcher("/api/**"))
			.ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**")))
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
			.authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.POST, "/register")
				.permitAll()
				.requestMatchers("/swagger-ui.html", "/api-docs/**", "/swagger-ui/**", "/swagger-resources/**",
						"/webjars/**")
				.permitAll()
				.requestMatchers("/actuator/health", "/actuator/info")
				.permitAll()
				.requestMatchers("/", "/calculator", "/register", "/login", "/calculate")
				.permitAll()
				.requestMatchers("/api/v1/contracts/**")
				.permitAll()
				.requestMatchers("/css/**", "/js/**", "/images/**")
				.permitAll()
				.anyRequest()
				.authenticated())
			.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/calculator", true).permitAll())
			.logout(logout -> logout.logoutSuccessUrl("/login").permitAll())
			.httpBasic(httpBasic -> httpBasic.realmName("Contract Calculator API"));

		if (h2ConsoleEnabled) {
			http.authorizeHttpRequests(auth -> auth.requestMatchers("/h2-console/**").permitAll())
				.headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
		}

		return http.build();
	}

}