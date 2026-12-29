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

    /** Defines public routes, administrator-only routes, and form-login behavior. */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Public pages, login, and static assets.
                .requestMatchers("/", "/login", "/register", "/error",
                 "/webjars/**", "/css/**", "/js/**", "/images/**").permitAll()
                // Administrative panels require the ADMIN role.
                .requestMatchers("/admin/**", "/panel/uzytkownicy/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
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

    /** Configures BCrypt as the application's password-hashing algorithm. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Loads login credentials and roles from the user table; password hashes are
     * retrieved only for authentication and are not exposed through user-facing DAOs.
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
