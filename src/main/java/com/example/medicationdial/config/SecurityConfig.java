package com.example.medicationdial.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/signup", "/login", "/css/**", "/js/**", "/error").permitAll()
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/user/**").hasRole("USER")
                                                .requestMatchers(HttpMethod.POST, "/user/*/cancel",
                                                                "/user/signup***")
                                                .hasRole("USER")
                                                .anyRequest().authenticated())

                                // POST /login isteğini Spring Security karşılar (controller'da POST yazılmaz).
                                // Kullanıcıyı UserService.loadUserByUsername ile bulur, şifreyi BCrypt ile kontrol eder.
                                .formLogin(form -> form.loginPage("/login")
                                                .usernameParameter("userEmail")
                                                .passwordParameter("userPassword")
                                                .defaultSuccessUrl("/home", true)
                                                .failureUrl("/login?error")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/login?logout")
                                                .permitAll());
                return http.build();
        }
}
