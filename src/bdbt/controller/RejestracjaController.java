package bdbt.controller;

import bdbt.dao.UzytkownikDao;
import bdbt.model.Uzytkownik;
import bdbt.util.UserValidation;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RejestracjaController {

    private final UzytkownikDao dao;
    private final PasswordEncoder encoder;

    public RejestracjaController(UzytkownikDao dao, PasswordEncoder encoder) {
        this.dao = dao;
        this.encoder = encoder;
    }

    @GetMapping("/register")
    public String form() {
        return "rejestracja";
    }

    /**
     * Validates registration fields, hashes the password, and returns submitted values
     * with validation errors when account creation fails.
     */
    @PostMapping("/register")
    public String submit(@RequestParam(defaultValue = "") String firstName,
                         @RequestParam(defaultValue = "") String lastName,
                         @RequestParam(defaultValue = "") String username,
                         @RequestParam(defaultValue = "") String gender,
                         @RequestParam(defaultValue = "") String email,
                         @RequestParam(defaultValue = "") String phone,
                         @RequestParam(defaultValue = "") String password,
                         @RequestParam(defaultValue = "") String passwordConfirm,
                         Model model) {

        String cFirstName = firstName.trim();
        String cLastName = lastName.trim();
        String cUsername = username.trim();
        String cGender = gender.trim();
        String cEmail = email.trim();
        String cPhone = UserValidation.normalizePhone(phone);

        List<String> errors = new ArrayList<>();
        if (cFirstName.isEmpty() || cFirstName.length() > 50) {
            errors.add("Imię jest wymagane i może mieć maksymalnie 50 znaków.");
        }
        if (cLastName.isEmpty() || cLastName.length() > 60) {
            errors.add("Nazwisko jest wymagane i może mieć maksymalnie 60 znaków.");
        }
        if (UserValidation.isInvalidUsername(cUsername)) {
            errors.add("Login musi mieć 3–30 znaków (litery, cyfry, ., _ lub -).");
        }
        if (!cGender.equals("K") && !cGender.equals("M")) {
            errors.add("Wybierz płeć.");
        }
        if (UserValidation.isInvalidEmail(cEmail)) {
            errors.add("Podaj poprawny adres e-mail w formacie nazwa@domena (np. jan@domena.pl).");
        }
        if (UserValidation.isInvalidPhone(cPhone)) {
            errors.add("Numer telefonu musi mieć od 9 do 13 znaków (wyłącznie cyfry lub + na początku).");
        }
        if (password.length() < 8 || password.length() > 72) {
            errors.add("Hasło musi mieć 8–72 znaków.");
        }
        if (!password.equals(passwordConfirm)) {
            errors.add("Hasła się różnią.");
        }

        if (errors.isEmpty()) {
            try {
                Uzytkownik user = new Uzytkownik(
                        0, cUsername, cEmail, cPhone, cFirstName, cLastName, cGender,
                        "USER", Uzytkownik.PROFIL_BRAK, null, null, null, null, null, null);
                dao.create(user, encoder.encode(password));
                return "redirect:/login?registered";
            } catch (DuplicateKeyException e) {
                errors.add("Login, e-mail lub telefon jest już zajęty.");
            }
        }

        model.addAttribute("errors", errors);
        model.addAttribute("firstName", cFirstName);
        model.addAttribute("lastName", cLastName);
        model.addAttribute("username", cUsername);
        model.addAttribute("gender", cGender);
        model.addAttribute("email", cEmail);
        model.addAttribute("phone", UserValidation.formatPhone(cPhone));
        return "rejestracja";
    }
}
