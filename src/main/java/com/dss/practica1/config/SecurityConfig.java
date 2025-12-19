package com.dss.practica1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
//@EnableWebSecurity(debug = true)
@EnableWebSecurity()
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Allow APIs without CSRF
            //.csrf(csrf -> csrf.ignoringRequestMatchers("/api/products/**","/api/cart/**","/cart/**", "/products", "/login"))
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**","/cart/**", "/products","/login"))
            

            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                // Allow REST API (ALL METHODS: GET, POST, DELETE…)
                .requestMatchers("/api/products/**","/api/cart/**", "/login").permitAll()
                //.requestMatchers("/api/**","/api/cart/**").permitAll()

                // Public static pages
                .requestMatchers("/", "/index", "/index.html", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

                // Public product browsing (MVC)
                .requestMatchers(HttpMethod.GET, "/products", "/products/**", "/cart", "/cart/**").permitAll()
	            .requestMatchers(HttpMethod.POST, "/cart/**").permitAll()

                // Admin-only pages
                .requestMatchers("/admin/**",
                                 "/products/add",
                                 "/products/edit/**",
                                 "/products/delete/**")
                .hasRole("ADMIN")

                // Everything else requires login
                .anyRequest().authenticated()
            )

            // Browser login
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/admin", true)
                .permitAll()
            );

        return http.build();
    }

	@Bean
	WebSecurityCustomizer ignoringCustomizer() {
		  return (web) -> web.ignoring().requestMatchers("/h2-console/**");
	}
}