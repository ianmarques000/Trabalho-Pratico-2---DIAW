package br.com.diaw.aluguel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/login", "/acesso-negado", "/error").permitAll()

                .requestMatchers(HttpMethod.GET, "/clientes/novo").permitAll()
                .requestMatchers(HttpMethod.POST, "/clientes").permitAll()

                .requestMatchers(HttpMethod.GET, "/clientes").hasRole("AGENTE")

                .requestMatchers(HttpMethod.GET, "/clientes/*/editar").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PUT, "/clientes/*").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.DELETE, "/clientes/*").hasRole("CLIENTE")

                .requestMatchers(HttpMethod.GET, "/agentes/novo").permitAll()
                .requestMatchers(HttpMethod.POST, "/agentes").permitAll()
                .requestMatchers("/agentes", "/agentes/**").hasRole("AGENTE")

                .requestMatchers(HttpMethod.GET, "/pedidos/novo").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.POST, "/pedidos").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/pedidos/*/editar").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PUT, "/pedidos/*").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.POST, "/pedidos/*/cancelar").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/pedidos/pendentes").hasRole("AGENTE")
                .requestMatchers(HttpMethod.POST, "/pedidos/*/avaliacao", "/pedidos/*/execucao",
                    "/pedidos/*/contrato").hasRole("AGENTE")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("senha")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?erro")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?saiu"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/acesso-negado"));
        return http.build();
    }
}
