// configuración de Spring Security.
// Usuarios (en memoria):
//   - cc5002  / examen2026-2  -> roles ADMIN y AUDITOR
//   - auditor / log-auditor   -> rol AUDITOR
// Reglas:
//   - /admin-registros -> solo ADMIN
//   - /mensajes-log    -> AUDITOR (cc5002 y auditor)
//   - toda lo demás    -> público

package cl.uchile.cc5002.tarea4.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin-registros", "/admin-registros/**").hasRole("ADMIN")
                        .requestMatchers("/mensajes-log", "/mensajes-log/**").hasRole("AUDITOR")
                        .anyRequest().permitAll()
                )
                .formLogin(Customizer.withDefaults())          // usa el /login por defecto de Spring
                .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }

    // las contraseñas se guardan cifradas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager usuarios(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("cc5002")
                .password(encoder.encode("examen2026-2"))
                .roles("ADMIN", "AUDITOR")
                .build();

        UserDetails auditor = User.withUsername("auditor")
                .password(encoder.encode("log-auditor"))
                .roles("AUDITOR")
                .build();

        return new InMemoryUserDetailsManager(admin, auditor);
    }
}