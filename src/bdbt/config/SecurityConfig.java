package bdbt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // TYMCZASOWO: na razie dane logowania są w kodzie.
    // Docelowo zastąpi je zapytanie do tabeli UZYTKOWNICY (patrz userDetailsService).
    private static final String USER = "admin";
    private static final String PASSWORD = "pass";

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // jedyna strona dostępna bez logowania (plus samo logowanie i zasoby statyczne)
                .requestMatchers("/", "/login", "/register", "/error",
                 "/webjars/**", "/css/**", "/js/**", "/images/**").permitAll()
                // TODO: ograniczyć /admin/** do roli ADMIN; obecnie wystarczy zalogowanie.
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")           // GET /login -> login.html, POST /login -> sprawdzenie
                .defaultSuccessUrl("/panel")   // po zalogowaniu (lub wraca do żądanej strony)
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

    // To jest miejsce na przyszłe zapytanie do bazy: po username pobierz wiersz
    // z tabeli UZYTKOWNICY i zwróć User z hash_hasla. Spring sam porówna hasło.
    @Bean
    UserDetailsService userDetailsService(PasswordEncoder encoder) {
        String hash = encoder.encode(PASSWORD); // hasło jawne nie jest porównywane wprost
        return username -> {
            if (!USER.equals(username)) {
                throw new UsernameNotFoundException("Nie znaleziono użytkownika");
            }
            return User.withUsername(USER).password(hash).roles("USER").build();
        };
    }
}