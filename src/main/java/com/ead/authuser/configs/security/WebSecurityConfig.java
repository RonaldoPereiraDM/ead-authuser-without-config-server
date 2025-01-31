package com.ead.authuser.configs.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.http.HttpMethod.GET;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
public class WebSecurityConfig {

    private static final String[] AUTH_WHITELIST = {
            "/auth/**"
    };

    private final UserDetailsService userDetailsService;
    private final AuthenticationEntryPointImpl authenticationEntryPoint;

    public WebSecurityConfig(
            UserDetailsService userDetailsService,
            AuthenticationEntryPointImpl authenticationEntryPoint
    ) {
        this.userDetailsService = userDetailsService;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Configura regras de autorização para requisições HTTP
                .authorizeHttpRequests((authorize) -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // sem necessidade de autenticar nos endpoints presentes em AUTH_WHITELIST
                        .requestMatchers(AUTH_WHITELIST).permitAll()
                        .requestMatchers(GET, "/users/**").hasRole("ADMIN")
                        // Requer autenticação para qualquer requisição
                        .anyRequest().authenticated()
                )
                // Habilita autenticação HTTP Basic com configuração costumizada
                .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint))
                // Habilita login por formulário com configuração padrão
                .formLogin(Customizer.withDefaults())
                // Desabilita proteção CSRF (Cross-Site Request Forgery)
                .csrf(AbstractHttpConfigurer::disable);
        // Constrói e retorna a cadeia de filtros configurada
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    //Cria um bean que fornece codificação de senhas usando BCrypt
    //BCrypt é um algoritmo seguro que adiciona salt e hash às senhas
    //Recomendado para uso em produção
    //Integra-se com Spring Security para criptografar senhas automaticamente
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}