package bdbt.controller;

import bdbt.dao.UzytkownikDao;
import bdbt.model.Uzytkownik;
import bdbt.util.UserValidation;
import java.security.Principal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the administrator user-management subpanel under {@code /panel/uzytkownicy}.
 * Supports full CRUD on {@code Uzytkownicy} (including optional password reset) and
 * subtype assignment ({@code Wspinacze} / {@code Przewodnicy}).
 */
@Controller
@RequestMapping("/panel/uzytkownicy")
public class AdminUzytkownikController {

    private static final Set<String> VALID_GENDERS = Set.of("K", "M");
    private static final Set<String> VALID_ROLES = Set.of("USER", "ADMIN");
    private static final Set<String> VALID_PROFILES = Set.of(
            Uzytkownik.PROFIL_BRAK,
            Uzytkownik.PROFIL_WSPINACZ,
            Uzytkownik.PROFIL_PRZEWODNIK
    );

    private final UzytkownikDao dao;
    private final PasswordEncoder encoder;

    public AdminUzytkownikController(UzytkownikDao dao, PasswordEncoder encoder) {
        this.dao = dao;
        this.encoder = encoder;
    }

    /** Displays the table of all users with their roles and profile types. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("uzytkownicy", dao.findAll());
        return "admin/uzytkownicy";
    }

    /** Opens an empty form to add a new user. */
    @GetMapping("/nowy")
    public String newForm(Model model) {
        Uzytkownik empty = new Uzytkownik(
                0, "", "", "", "", "", "", "USER",
                Uzytkownik.PROFIL_WSPINACZ,
                "nowicjusz", "", "początkujący",
                "", null, ""
        );
        populateForm(model, empty, false, "", List.of());
        return "admin/uzytkownik-form";
    }

    /** Validates and creates a new user with optional climber or guide profile. */
    @PostMapping
    public String create(
            @RequestParam(defaultValue = "") String imie,
            @RequestParam(defaultValue = "") String nazwisko,
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String plec,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String nrTelefonu,
            @RequestParam(defaultValue = "USER") String rola,
            @RequestParam(defaultValue = Uzytkownik.PROFIL_BRAK) String typProfilu,
            @RequestParam(defaultValue = "") String ranga,
            @RequestParam(defaultValue = "") String nrPolisyNnw,
            @RequestParam(defaultValue = "") String poziomZaawansowania,
            @RequestParam(defaultValue = "") String nrLicencji,
            @RequestParam(defaultValue = "") String dataWaznosciLicencji,
            @RequestParam(defaultValue = "") String jezykiObce,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String passwordConfirm,
            Model model,
            RedirectAttributes redirect
    ) {
        List<String> errors = new ArrayList<>();
        Uzytkownik user = validateAndBuild(
                0, imie, nazwisko, username, plec, email, nrTelefonu, rola, typProfilu,
                ranga, nrPolisyNnw, poziomZaawansowania,
                nrLicencji, dataWaznosciLicencji, jezykiObce,
                password, passwordConfirm, false, errors
        );

        if (errors.isEmpty()) {
            try {
                dao.create(user, encoder.encode(password));
                redirect.addFlashAttribute("komunikat", "Dodano użytkownika " + user.username() + ".");
                return "redirect:/panel/uzytkownicy";
            } catch (DuplicateKeyException e) {
                errors.add(formatDuplicateError(e));
            } catch (DataIntegrityViolationException e) {
                errors.add(formatIntegrityError(e, false));
            }
        }

        populateForm(model, user, false, dataWaznosciLicencji, errors);
        return "admin/uzytkownik-form";
    }

    /** Opens the edit form for the selected user. */
    @GetMapping("/{nr}/edytuj")
    public String editForm(@PathVariable int nr, Model model, RedirectAttributes redirect) {
        Optional<Uzytkownik> found = dao.findById(nr);
        if (found.isEmpty()) {
            redirect.addFlashAttribute("blad", "Nie znaleziono użytkownika o ID " + nr + ".");
            return "redirect:/panel/uzytkownicy";
        }
        Uzytkownik user = found.get();
        String licencjaStr = user.dataWaznosciLicencji() != null
                ? user.dataWaznosciLicencji().toString()
                : "";
        populateForm(model, user, true, licencjaStr, List.of());
        return "admin/uzytkownik-form";
    }

    /** Validates and updates user data, optionally replacing the password when provided. */
    @PostMapping("/{nr}/edytuj")
    public String update(
            @PathVariable int nr,
            @RequestParam(defaultValue = "") String imie,
            @RequestParam(defaultValue = "") String nazwisko,
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String plec,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String nrTelefonu,
            @RequestParam(defaultValue = "USER") String rola,
            @RequestParam(defaultValue = Uzytkownik.PROFIL_BRAK) String typProfilu,
            @RequestParam(defaultValue = "") String ranga,
            @RequestParam(defaultValue = "") String nrPolisyNnw,
            @RequestParam(defaultValue = "") String poziomZaawansowania,
            @RequestParam(defaultValue = "") String nrLicencji,
            @RequestParam(defaultValue = "") String dataWaznosciLicencji,
            @RequestParam(defaultValue = "") String jezykiObce,
            @RequestParam(defaultValue = "") String password,
            @RequestParam(defaultValue = "") String passwordConfirm,
            Model model,
            RedirectAttributes redirect
    ) {
        List<String> errors = new ArrayList<>();
        Uzytkownik user = validateAndBuild(
                nr, imie, nazwisko, username, plec, email, nrTelefonu, rola, typProfilu,
                ranga, nrPolisyNnw, poziomZaawansowania,
                nrLicencji, dataWaznosciLicencji, jezykiObce,
                password, passwordConfirm, true, errors
        );

        if (errors.isEmpty()) {
            try {
                String newHash = password.isEmpty() ? null : encoder.encode(password);
                if (!dao.update(user, newHash)) {
                    redirect.addFlashAttribute("blad", "Nie znaleziono użytkownika o ID " + nr + ".");
                    return "redirect:/panel/uzytkownicy";
                }
                String msg = newHash == null
                        ? "Zaktualizowano dane użytkownika " + user.username() + "."
                        : "Zaktualizowano dane i hasło użytkownika " + user.username() + ".";
                redirect.addFlashAttribute("komunikat", msg);
                return "redirect:/panel/uzytkownicy";
            } catch (DuplicateKeyException e) {
                errors.add(formatDuplicateError(e));
            } catch (DataIntegrityViolationException e) {
                errors.add(formatIntegrityError(e, true));
            }
        }

        populateForm(model, user, true, dataWaznosciLicencji, errors);
        return "admin/uzytkownik-form";
    }

    /** Deletes a user if no other records reference them via foreign keys. */
    @PostMapping("/{nr}/usun")
    public String delete(@PathVariable int nr, Principal principal, RedirectAttributes redirect) {
        Optional<Uzytkownik> found = dao.findById(nr);
        if (found.isEmpty()) {
            redirect.addFlashAttribute("blad", "Nie znaleziono użytkownika o ID " + nr + ".");
            return "redirect:/panel/uzytkownicy";
        }
        if (principal != null && found.get().username().equals(principal.getName())) {
            redirect.addFlashAttribute("blad", "Nie możesz usunąć aktualnie zalogowanego konta.");
            return "redirect:/panel/uzytkownicy";
        }

        try {
            if (dao.deleteById(nr)) {
                redirect.addFlashAttribute("komunikat", "Usunięto użytkownika " + found.get().username() + ".");
            } else {
                redirect.addFlashAttribute("blad", "Nie udało się usunąć użytkownika.");
            }
        } catch (DataIntegrityViolationException e) {
            if (extractOracleErrorCode(e) == 2292) {
                redirect.addFlashAttribute(
                        "blad",
                        "Nie można usunąć użytkownika „" + found.get().username()
                                + "”, ponieważ jest powiązany z innymi danymi (wyjazdy, posty, komentarze lub zdobyte szczyty)."
                );
            } else {
                redirect.addFlashAttribute("blad", "Nie udało się usunąć użytkownika z powodu naruszenia spójności danych.");
            }
        }
        return "redirect:/panel/uzytkownicy";
    }

    /**
     * Validates submitted user and subtype fields, adds field errors, and builds the
     * normalized user record used for both creation and editing.
     */
    private Uzytkownik validateAndBuild(
            int nrUzytkownika,
            String imie, String nazwisko, String username, String plec,
            String email, String nrTelefonu, String rola, String typProfilu,
            String ranga, String nrPolisyNnw, String poziomZaawansowania,
            String nrLicencji, String dataWaznosciLicencji, String jezykiObce,
            String password, String passwordConfirm,
            boolean editing,
            List<String> errors
    ) {
        String cImie = imie.trim();
        String cNazwisko = nazwisko.trim();
        String cUsername = username.trim();
        String cPlec = plec.trim();
        String cEmail = email.trim();
        String cTel = UserValidation.normalizePhone(nrTelefonu);
        String cRola = rola.trim();
        String cProfil = typProfilu.trim();

        String cRanga = ranga.trim();
        String cPolisa = nrPolisyNnw.isBlank() ? null : nrPolisyNnw.trim();
        String cPoziom = poziomZaawansowania.trim();

        String cLicencja = nrLicencji.trim();
        String cJezyki = jezykiObce.trim();
        LocalDate parsedLicencjaDate = null;

        if (cImie.isEmpty() || cImie.length() > 50) {
            errors.add("Imię jest wymagane i może mieć maksymalnie 50 znaków.");
        }
        if (cNazwisko.isEmpty() || cNazwisko.length() > 60) {
            errors.add("Nazwisko jest wymagane i może mieć maksymalnie 60 znaków.");
        }
        if (UserValidation.isInvalidUsername(cUsername)) {
            errors.add("Login musi mieć 3–30 znaków (litery, cyfry, ., _ lub -).");
        }
        if (!VALID_GENDERS.contains(cPlec)) {
            errors.add("Wybierz poprawną płeć.");
        }
        if (UserValidation.isInvalidEmail(cEmail)) {
            errors.add("Podaj poprawny adres e-mail w formacie nazwa@domena (np. jan@domena.pl).");
        }
        if (UserValidation.isInvalidPhone(cTel)) {
            errors.add("Numer telefonu musi mieć od 9 do 13 znaków (wyłącznie cyfry lub + na początku).");
        }
        if (!VALID_ROLES.contains(cRola)) {
            errors.add("Wybierz poprawną rolę (USER lub ADMIN).");
            cRola = "USER";
        }
        if (!VALID_PROFILES.contains(cProfil)) {
            errors.add("Wybierz poprawny typ profilu.");
            cProfil = Uzytkownik.PROFIL_BRAK;
        }

        if (Uzytkownik.PROFIL_WSPINACZ.equals(cProfil)) {
            if (cRanga.isEmpty() || cRanga.length() > 40) {
                errors.add("Ranga wspinacza jest wymagana (maks. 40 znaków).");
            }
            if (cPoziom.isEmpty() || cPoziom.length() > 20) {
                errors.add("Poziom zaawansowania wspinacza jest wymagany (maks. 20 znaków).");
            }
            if (cPolisa != null && cPolisa.length() > 30) {
                errors.add("Numer polisy NNW może mieć maksymalnie 30 znaków.");
            }
        } else if (Uzytkownik.PROFIL_PRZEWODNIK.equals(cProfil)) {
            if (cLicencja.isEmpty() || cLicencja.length() > 30) {
                errors.add("Numer licencji przewodnika jest wymagany (maks. 30 znaków).");
            }
            if (dataWaznosciLicencji.isBlank()) {
                errors.add("Data ważności licencji przewodnika jest wymagana.");
            } else {
                try {
                    parsedLicencjaDate = LocalDate.parse(dataWaznosciLicencji.trim());
                } catch (DateTimeParseException e) {
                    errors.add("Data ważności licencji musi mieć format RRRR-MM-DD.");
                }
            }
            if (cJezyki.isEmpty() || cJezyki.length() > 100) {
                errors.add("Języki obce przewodnika są wymagane (maks. 100 znaków).");
            }
        }

        boolean passwordProvided = !password.isEmpty() || !passwordConfirm.isEmpty();
        if (!editing || passwordProvided) {
            if (password.length() < 8 || password.length() > 72) {
                errors.add("Hasło musi mieć od 8 do 72 znaków.");
            }
            if (!password.equals(passwordConfirm)) {
                errors.add("Podane hasła różnią się.");
            }
        }

        return new Uzytkownik(
                nrUzytkownika,
                cUsername,
                cEmail,
                cTel,
                cImie,
                cNazwisko,
                cPlec,
                cRola,
                cProfil,
                cRanga,
                cPolisa,
                cPoziom,
                cLicencja,
                parsedLicencjaDate,
                cJezyki
        );
    }

    private void populateForm(Model model, Uzytkownik user, boolean editing,
                              String dataWaznosciLicencji, List<String> errors) {
        model.addAttribute("uzytkownik", user);
        model.addAttribute("formattedPhone", UserValidation.formatPhone(user.nrTelefonu()));
        model.addAttribute("editing", editing);
        model.addAttribute("dataWaznosciLicencji", dataWaznosciLicencji);
        model.addAttribute("errors", errors);
    }

    /** Maps database unique-constraint names to actionable form messages. */
    private String formatDuplicateError(DuplicateKeyException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage().toUpperCase();
        if (msg.contains("PRZEWODNIK__UN")) {
            return "Numer licencji przewodnika jest już zajęty.";
        }
        if (msg.contains("UZYTKOWNIK_USERNAME_UN")) {
            return "Podany login jest już zajęty.";
        }
        if (msg.contains("UZYTKOWNIK_EMAIL_UN")) {
            return "Podany adres e-mail jest już zajęty.";
        }
        if (msg.contains("UZYTKOWNIK_NR_TELEFONU_UN")) {
            return "Podany numer telefonu jest już zajęty.";
        }
        return "Login, e-mail, telefon lub numer licencji jest już zajęty.";
    }

    /** Converts known Oracle integrity errors into form messages. */
    private String formatIntegrityError(DataIntegrityViolationException e, boolean editing) {
        int code = extractOracleErrorCode(e);
        if (code == 2292 && editing) {
            return "Nie można zmienić typu profilu z przewodnika, ponieważ ten użytkownik jest przypisany do wyjazdów.";
        }
        if (code == 2290) {
            return "Jedna z wprowadzonych wartości nie spełnia wymagań bazy danych.";
        }
        return "Nie udało się zapisać użytkownika z powodu naruszenia ograniczeń bazy danych.";
    }

    /** Finds the Oracle error code in the wrapped SQL exception chain. */
    private int extractOracleErrorCode(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                return sqlException.getErrorCode();
            }
            current = current.getCause();
        }
        return -1;
    }
}
