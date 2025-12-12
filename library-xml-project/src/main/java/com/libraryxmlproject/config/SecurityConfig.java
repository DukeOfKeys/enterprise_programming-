package com.libraryxmlproject.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. Статические ресурсы и страницы входа/регистрации ВСЕГДА открыты
                        .requestMatchers("/register", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                        // 2. Доступ к ролевым путям
                        .requestMatchers("/librarian/**").hasRole("LIBRARIAN")
                        .requestMatchers("/reader/**").hasRole("READER")
                        // 3. Все остальное требует авторизации
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login") // Указываем URL нашей страницы
                        .loginProcessingUrl("/login") // Куда отправлять POST форму
                        // ВАЖНО: Используем successHandler для перенаправления по ролям
                        .successHandler(myAuthenticationSuccessHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    // Логика перенаправления после успешного входа
    @Bean
    public AuthenticationSuccessHandler myAuthenticationSuccessHandler() {
        return (request, response, authentication) -> {
            var authorities = authentication.getAuthorities();
            String redirectUrl = "/";

            // Проверяем роль и выбираем URL
            if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_LIBRARIAN"))) {
                redirectUrl = "/librarian/books";
            } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_READER"))) {
                redirectUrl = "/reader/books";
            }

            // Выполняем редирект
            response.sendRedirect(redirectUrl);
        };
    }
}