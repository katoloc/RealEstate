package com.example.LANDMAP.config;

import com.example.LANDMAP.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider authenticationProvider) throws Exception {
        http.csrf(csrf -> csrf.disable()) // Keep CSRF disabled for easier development
            .authorizeHttpRequests(authz -> authz
                // Public pages
                .requestMatchers(
                    "/", "/home", "/about", "/contact", "/blog/**", "/pricing", "/faq", "/privacy",
                    "/properties/**", "/property/**", "/register", "/reset-password", "/login",
                    "/css/**", "/js/**", "/images/**", "/icons/**", "/font/**", "/assets/**",
                    "/error", "/favicon.ico", "/chat", "/chat/send", "/clear"
                ).permitAll()
                // Dashboard pages (for authenticated users)
                .requestMatchers("/dashboard/**").authenticated()
                // Admin only pages
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Any other request needs authentication
                .anyRequest().authenticated() // Back to normal security
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutRequestMatcher(request -> 
                    request.getServletPath().equals("/logout") && 
                    (request.getMethod().equals("POST") || request.getMethod().equals("GET"))
                )
                .permitAll()
            )
            .authenticationProvider(authenticationProvider);

        return http.build();
    }
}
