/* CONTRIBUTORS: Claudia Rush, rayana gottschall */
package com.ymca.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import com.ymca.services.CustomUserDetailsService;

// The Spring Security configuration, handles authentication/security
@Configuration
@EnableWebSecurity
public class SecurityConfig{

    private final CustomUserDetailsService userDetailsService;


    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                // Allow everyone access to login and home pages
                .requestMatchers("/home.css", "/home", "/", "/static/**", "/css/**", 
                "/js/**", "/images/**", "/login", "/register", "/help", "/register/save", 
                "/programs", "/upcoming-programs").permitAll()  
                // Allow access to admin
                .requestMatchers("/admin-dashboard", "/addProgram", "/addStaff", 
                "/class-details", "/admin.css").hasRole("ADMIN")
                // Allow access to user
                .requestMatchers("user-dashboard", "/user/register-class", 
                    "/user/user-dashboard", "/user-class-details", "/user/account-details", "/user.css").hasRole("USER")
                .requestMatchers("/user/unregister/**", "/user/register/**").hasRole("USER")
                // Allow access to instructor
                .requestMatchers("/instructor-dashboard", "/class-roster", "/staff/roster/**", "/instructor.css").hasRole("INSTRUCTOR")
                .anyRequest().authenticated()  // Require authentication for other pages
            )
            .formLogin(form -> form
                .loginPage("/home") // Not really the login page, just where the website defaults to
                .loginProcessingUrl("/login")
                .failureUrl("/login?error=true")
                .successHandler(myAuthenticationSuccessHandler())
                .permitAll()  // Allow everyone to access the login page
            )
            .logout(logout -> logout
                .permitAll()  // Allow everyone to log out
                .logoutUrl("/logout") 
                .logoutSuccessUrl("/home")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
            )
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()) // Cookie-based CSRF token handling
            );
        
        return http.build(); // Build the HttpSecurity object to apply the configurations
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(authProvider);
    }

    @Bean
    public AuthenticationSuccessHandler myAuthenticationSuccessHandler(){
        return new MySimpleUrlAuthenticationSuccessHandler();
    }

}
