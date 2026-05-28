package com.healthtrack.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService,
                          JwtAuthenticationFilter jwtAuthFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthFilter      = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // CSRF via cookie : compatible avec les sessions STATELESS (pas de HttpSession)
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler)
                .ignoringRequestMatchers(
                    "/rendezvous/**",
                    "/account/logout",
                    "/account/update-profile",
                    "/admin/**",
                    "/medecins/**",
                    "/patients/**"
                )
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy())
            )
            .authorizeHttpRequests(auth -> auth
                // Routes publiques
                .requestMatchers(
                    "/", "/account/login", "/account/signup",
                    "/css/**", "/js/**", "/images/**", "/uploads/**",
                    "/webjars/**", "/rendezvous/liste-medecins",
                    "/error/**"
                ).permitAll()
                // Routes protégées par rôle
                .requestMatchers("/admin/**").hasRole("Admin")
                .requestMatchers("/medecins/**").hasRole("Medecin")
                .requestMatchers("/patients/**").hasRole("Patient")
                // Toutes les autres routes nécessitent une authentification
                .anyRequest().authenticated()
            )
            // Désactiver le formulaire de login par défaut (on gère le nôtre)
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())
            // Ajouter le filtre JWT avant le filtre d'authentification standard
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex -> ex
                // Rediriger vers /account/login si non authentifié
                .authenticationEntryPoint((request, response, e) ->
                    response.sendRedirect(request.getContextPath() + "/account/login"))
                // Rediriger vers /error/403 si accès refusé
                .accessDeniedHandler((request, response, e) ->
                    response.sendRedirect(request.getContextPath() + "/error/403"))
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
