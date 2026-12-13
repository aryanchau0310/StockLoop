
package com.stockloop.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomUserDetailsService userDetailsService) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth
            		.requestMatchers(
            			    "/",
            			    "/index.html",
            			    "/login.html",
            			    "/register.html",
            			    "/seller.html",
            			    "/buyer.html",
            			    "/admin.html",
            			    "/css/**",
            			    "/js/**",
            			    "/favicon.ico",
            			    "/error"
            			).permitAll()
            		
            		 .requestMatchers("/api/auth/**").permitAll()

            	    .requestMatchers(HttpMethod.GET, "/api/products/**")
            	        .hasAnyRole("SELLER", "BUYER", "ADMIN")

            	    .requestMatchers(HttpMethod.POST, "/api/products/**")
            	        .hasAnyRole("SELLER", "ADMIN")

            	    .requestMatchers(HttpMethod.GET, "/api/inventory/**")
            	        .hasAnyRole("SELLER", "ADMIN")

            	    .requestMatchers(HttpMethod.POST, "/api/inventory/**")
            	        .hasAnyRole("SELLER", "ADMIN")

            	    .requestMatchers(HttpMethod.PUT, "/api/inventory/**")
            	        .hasAnyRole("SELLER", "ADMIN")

            	    .requestMatchers("/api/admin/**").hasRole("ADMIN")

            	    .requestMatchers(HttpMethod.POST, "/api/demand/**")
            	        .hasAnyRole("BUYER", "ADMIN")
            	        
            	        .requestMatchers(HttpMethod.POST, "/api/matches/generate")
            	        .hasRole("BUYER")

            	    .requestMatchers(HttpMethod.GET, "/api/matches/**")
            	        .hasAnyRole("BUYER", "SELLER")
            	        
            	        .requestMatchers("/api/offers/**")
            	        .hasAnyRole("BUYER", "SELLER")
            	        
            	        .requestMatchers("/api/transfers/**")
            	        .hasAnyRole("BUYER", "SELLER")
            	        
            	        .requestMatchers("/api/intelligence/**").hasRole("SELLER")
            	        
            	        .requestMatchers("/api/intelligence/**").hasRole("SELLER")
            	        
            	        .requestMatchers("/api/intelligence/demand")
            	        .hasAnyRole("SELLER", "BUYER", "ADMIN")
            	        
            	        .requestMatchers("/api/intelligence/matches/**")
            	        .hasAnyRole("SELLER", "BUYER")
            	        
            	        .requestMatchers("/api/ai/analyze-inventory/**")
            	        .hasRole("SELLER")
            	        
            	        .requestMatchers("/api/ai/analyze-pricing/**").hasRole("SELLER")
            	        
            	        .requestMatchers("/api/ai/analyze-demand")
            	        .hasAnyRole("SELLER", "BUYER", "ADMIN")

            	    .requestMatchers("/api/ai/explain-match/**")
            	        .hasAnyRole("SELLER", "BUYER")

            	    .anyRequest().authenticated()
            	)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
