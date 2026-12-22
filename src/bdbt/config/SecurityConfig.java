package bdbt.config;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // strony dostępne bez logowania (plus samo logowanie i zasoby statyczne)
                .requestMatchers("/", "/login", "/register", "/error",
                 "/webjars/**", "/css/**", "/js/**", "/images/**").permitAll()
                // panele administracyjne wymagają roli ADMIN
                .requestMatchers("/admin/**", "/panel/uzytkownicy/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")           // GET /login -> login.html, POST /login -> sprawdzenie
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    response.sendRedirect(request.getContextPath() + (isAdmin ? "/panel" : "/posty"));
                })
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Pobiera użytkownika z tabeli Uzytkownicy na podstawie loginu.
     * Parametry połączenia z Oracle pochodzą ze zmiennych środowiskowych
     * (SPRING_DATASOURCE_*), z których Spring Boot buduje JdbcTemplate.
     */
    @Bean
    UserDetailsService userDetailsService(JdbcTemplate jdbc) {
        return username -> {
            List<UserDetails> users = jdbc.query("""
                SELECT username, hash_hasla, rola
                FROM Uzytkownicy
                WHERE username = ?
                """,
                (rs, rowNum) -> User.withUsername(rs.getString("username"))
                    .password(rs.getString("hash_hasla").trim())
                    .roles(rs.getString("rola").trim())
                    .build(),
                username
            );
            if (users.isEmpty()) {
                throw new UsernameNotFoundException("Nie znaleziono użytkownika: " + username);
            }
            return users.get(0);
        };
    }
}
