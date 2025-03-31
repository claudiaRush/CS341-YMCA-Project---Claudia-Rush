package com.ymca.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig{

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/home.css", "/home", "/", "/static/**", "/login").permitAll()  // Allow access to login and home pages
                .anyRequest().authenticated()  // Require authentication for other pages
            )
            .formLogin(form -> form
                .loginPage("/home")  // use home page as login (for now at least)
                .loginProcessingUrl("/login")
                .permitAll()  // Allow everyone to access the login page
            )
            .logout(logout -> logout
                .permitAll()  // Allow everyone to log out
            );
        
        return http.build(); // Important: you need to build the HttpSecurity object to apply the configurations
    }

}
