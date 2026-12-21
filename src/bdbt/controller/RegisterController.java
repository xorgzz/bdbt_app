package bdbt.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public RegisterController(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @GetMapping("/register")
    public String form() {
        return "register";
    }

    @PostMapping("/register")
    public String submit(@RequestParam String firstName,
                         @RequestParam String lastName,
                         @RequestParam String username,
                         @RequestParam String gender,
                         @RequestParam String email,
                         @RequestParam String phone,
                         @RequestParam String password,
                         @RequestParam String passwordConfirm,
                         Model model) {

        List<String> errors = new ArrayList<>();
        if (username.length() < 3 || username.length() > 30) errors.add("Login musi mieć 3–30 znaków.");
        if (!gender.equals("K") && !gender.equals("M")) errors.add("Wybierz płeć.");
        if (password.length() < 8 || password.length() > 72) errors.add("Hasło musi mieć 8–72 znaków.");
        if (!password.equals(passwordConfirm)) errors.add("Hasła się różnią.");

        if (errors.isEmpty()) {
            try {
                jdbc.update("""
                    INSERT INTO Uzytkownicy
                      (nr_uzytkownika, username, email, nr_telefonu, imie, nazwisko, plec, hash_hasla)
                    VALUES (seq_uzytkownicy.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    username, email, phone, firstName, lastName, gender, encoder.encode(password));
                return "redirect:/login?registered";
            } catch (DuplicateKeyException e) {
                errors.add("Login, e-mail lub telefon jest już zajęty.");
            }
        }

        model.addAttribute("errors", errors);
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("username", username);
        model.addAttribute("gender", gender);
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);
        return "register";
    }
}