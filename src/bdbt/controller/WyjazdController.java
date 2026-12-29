package bdbt.controller;

import bdbt.model.Wyjazd;
import bdbt.repository.WyjazdRepository;
import bdbt.repository.WyjazdRepository.WynikZapisu;
import bdbt.util.OracleErrorCode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WyjazdController {

    private static final List<String> POZIOMY_TRUDNOSCI =
            List.of("łatwa", "średnia", "trudna");
    private static final BigDecimal MAX_CENA = new BigDecimal("99999999.99");

    private final WyjazdRepository repo;

    public WyjazdController(WyjazdRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/wyjazdy")
    public String lista(Model model, Principal principal, Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        model.addAttribute("wyjazdy", repo.findAll());
        model.addAttribute("zapisaneWyjazdy", repo.findZapisaneWyjazdy(principal.getName()));
        model.addAttribute("isAdmin", isAdmin);
        return "wyjazdy";
    }

    @GetMapping("/admin/wyjazdy")
    public String panelAdmina(Model model) {
        przygotujPanel(model, List.of(), "", "", "", "", "", "", "", "", "");
        return "admin/wyjazdy";
    }

    @GetMapping("/admin/wyjazdy/{nr}/edytuj")
    public String formularzEdycji(@PathVariable int nr, Model model,
                                   RedirectAttributes redirect) {
        return repo.findByNr(nr)
                .map(wyjazd -> {
                    model.addAttribute("wyjazd", wyjazd);
                    model.addAttribute("uczestnicy", repo.findUczestnicy(nr));
                    model.addAttribute("statusyPlatnosci", repo.findStatusyPlatnosci(nr));
                    model.addAttribute("dostepneStatusyPlatnosci",
                            WyjazdRepository.STATUSY_PLATNOSCI);
                    przygotujSlowniki(model);
                    ustawFormularz(model, wyjazd.nazwa(), wyjazd.cel(), wyjazd.od().toString(),
                            wyjazd.doDnia().toString(), wyjazd.cena().toPlainString(),
                            wyjazd.opis(), wyjazd.poziomTrudnosci(),
                            String.valueOf(wyjazd.nrTransportu()),
                            wyjazd.nrPrzewodnika() == null ? "" : wyjazd.nrPrzewodnika().toString());
                    return "admin/edytuj-wyjazd";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
                    return "redirect:/admin/wyjazdy";
                });
    }

    @PostMapping("/admin/wyjazdy")
    public String dodaj(@RequestParam(defaultValue = "") String nazwa,
                        @RequestParam(defaultValue = "") String cel,
                        @RequestParam(defaultValue = "") String od,
                        @RequestParam(defaultValue = "") String doDnia,
                        @RequestParam(defaultValue = "") String cena,
                        @RequestParam(defaultValue = "") String opis,
                        @RequestParam(defaultValue = "") String poziomTrudnosci,
                        @RequestParam(defaultValue = "") String nrPrzewodnika,
                        @RequestParam(defaultValue = "") String nrTransportu,
                        Model model) {
        DaneWyjazdu trip = parseWyjazd(nazwa, cel, od, doDnia, cena, opis,
                poziomTrudnosci, nrPrzewodnika, nrTransportu);
        List<String> errors = validateWyjazd(trip);
        if (!errors.isEmpty()) {
            przygotujPanel(model, errors, nazwa, cel, od, doDnia, cena, opis,
                    poziomTrudnosci, nrTransportu, nrPrzewodnika);
            return "admin/wyjazdy";
        }
        try {
            if (!repo.dodaj(trip.nazwa().trim(), trip.cel().trim(), trip.od(), trip.doDnia(),
                    trip.cena(), cleanOptional(opis), poziomTrudnosci, trip.nrPrzewodnika(),
                    trip.nrTransportu())) {
                przygotujPanel(model, List.of("Nie udało się dodać wyjazdu."), nazwa, cel, od,
                        doDnia, cena, opis, poziomTrudnosci, nrTransportu, nrPrzewodnika);
                return "admin/wyjazdy";
            }
        } catch (DataAccessException e) {
            String error = tripDatabaseError(e);
            if (error == null) {
                throw e;
            }
            przygotujPanel(model, List.of(error), nazwa, cel, od, doDnia, cena, opis,
                    poziomTrudnosci, nrTransportu, nrPrzewodnika);
            return "admin/wyjazdy";
        }
        return "redirect:/admin/wyjazdy";
    }

    @PostMapping("/admin/wyjazdy/{nr}")
    public String edytuj(@PathVariable int nr,
                         @RequestParam(defaultValue = "") String nazwa,
                         @RequestParam(defaultValue = "") String cel,
                         @RequestParam(defaultValue = "") String od,
                         @RequestParam(defaultValue = "") String doDnia,
                         @RequestParam(defaultValue = "") String cena,
                         @RequestParam(defaultValue = "") String opis,
                         @RequestParam(defaultValue = "") String poziomTrudnosci,
                         @RequestParam(defaultValue = "") String nrPrzewodnika,
                         @RequestParam(defaultValue = "") String nrTransportu,
                         Model model, RedirectAttributes redirect) {
        Wyjazd existing = repo.findByNr(nr).orElse(null);
        if (existing == null) {
            redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
            return "redirect:/admin/wyjazdy";
        }

        DaneWyjazdu trip = parseWyjazd(nazwa, cel, od, doDnia, cena, opis,
                poziomTrudnosci, nrPrzewodnika, nrTransportu);
        List<String> errors = validateWyjazd(trip);
        if (!errors.isEmpty()) {
            przygotujEdycje(model, nr, existing, errors, nazwa, cel, od, doDnia, cena,
                    opis, poziomTrudnosci, nrTransportu, nrPrzewodnika);
            return "admin/edytuj-wyjazd";
        }
        try {
            if (!repo.aktualizuj(nr, trip.nazwa().trim(), trip.cel().trim(), trip.od(),
                    trip.doDnia(), trip.cena(), cleanOptional(opis), poziomTrudnosci,
                    trip.nrPrzewodnika(), trip.nrTransportu())) {
                redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
            }
        } catch (DataAccessException e) {
            String error = tripDatabaseError(e);
            if (error == null) {
                throw e;
            }
            przygotujEdycje(model, nr, existing, List.of(error), nazwa, cel, od, doDnia,
                    cena, opis, poziomTrudnosci, nrTransportu, nrPrzewodnika);
            return "admin/edytuj-wyjazd";
        }
        return "redirect:/admin/wyjazdy";
    }

    /**
     * Attempts to register the signed-in user and reports the specific eligibility
     * outcome, including missing insurance or an expired guide license.
     */
    @PostMapping("/wyjazdy/{nr}/zapisz")
    public String zapisz(@PathVariable int nr, Principal principal,
                         RedirectAttributes redirect) {
        WynikZapisu wynik = repo.zapisz(nr, principal.getName());
        switch (wynik) {
            case ZAPISANO -> redirect.addFlashAttribute("komunikat", "Zapisano na wyjazd.");
            case JUZ_ZAPISANY -> redirect.addFlashAttribute("komunikat", "Jesteś już zapisany na ten wyjazd.");
            case BRAK_WYJAZDU -> redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
            case BRAK_POLISY -> redirect.addFlashAttribute("komunikat",
                    "Zapis na wyjazd wymaga numeru polisy NNW w profilu. Uzupełnij go w swoim profilu.");
            case NIEWAZNA_LICENCJA -> redirect.addFlashAttribute("komunikat",
                    "Licencja przewodnika nie obejmuje całego terminu tego wyjazdu.");
            case NIE_ZAPISANO -> redirect.addFlashAttribute("komunikat",
                    "Nie udało się zapisać na wyjazd. Spróbuj ponownie.");
        }
        return "redirect:/wyjazdy";
    }

    @PostMapping("/wyjazdy/{nr}/wypisz")
    public String wypisz(@PathVariable int nr, Principal principal,
                         RedirectAttributes redirect) {
        if (repo.wypisz(nr, principal.getName())) {
            redirect.addFlashAttribute("komunikat", "Wypisano z wyjazdu.");
        } else {
            redirect.addFlashAttribute("komunikat", "Nie byłeś zapisany na ten wyjazd.");
        }
        return "redirect:/wyjazdy";
    }

    @PostMapping("/admin/wyjazdy/{nr}/uczestnicy/usun")
    public String usunUczestnika(@PathVariable int nr,
                                 @RequestParam String username,
                                 RedirectAttributes redirect) {
        if (repo.wypisz(nr, username)) {
            redirect.addFlashAttribute("komunikat", "Usunięto użytkownika " + username + " z wyjazdu.");
        } else {
            redirect.addFlashAttribute("komunikat", "Nie znaleziono takiego zapisu na wyjazd.");
        }
        return "redirect:/admin/wyjazdy/" + nr + "/edytuj";
    }

    @PostMapping("/admin/wyjazdy/{nr}/uczestnicy/platnosc")
    public String zmienPlatnosc(@PathVariable int nr, @RequestParam String username,
                                @RequestParam(defaultValue = "") String status,
                                RedirectAttributes redirect) {
        if (!WyjazdRepository.STATUSY_PLATNOSCI.contains(status)) {
            redirect.addFlashAttribute("komunikat", "Wybierz prawidłowy status płatności.");
        } else if (repo.zmienStatusPlatnosci(nr, username, status)) {
            redirect.addFlashAttribute("komunikat", "Zmieniono status płatności.");
        } else {
            redirect.addFlashAttribute("komunikat", "Nie znaleziono uczestnika tego wyjazdu.");
        }
        return "redirect:/admin/wyjazdy/" + nr + "/edytuj";
    }

    @PostMapping("/admin/wyjazdy/{nr}/usun")
    public String usun(@PathVariable int nr) {
        repo.usun(nr);
        return "redirect:/admin/wyjazdy";
    }

    /**
     * Parses trip form values into typed fields while collecting date, price, guide,
     * and transport input errors instead of failing at the first invalid value.
     */
    private DaneWyjazdu parseWyjazd(String nazwa, String cel, String od, String doDnia,
                                 String cena, String opis, String poziomTrudnosci,
                                 String nrPrzewodnika, String nrTransportu) {
        List<String> errors = new ArrayList<>();
        LocalDate start = parseDate(od, "Data rozpoczęcia", errors);
        LocalDate end = parseDate(doDnia, "Data zakończenia", errors);
        BigDecimal price = null;
        try {
            if (cena.isBlank()) {
                errors.add("Cena jest wymagana.");
            } else {
                price = new BigDecimal(cena).setScale(2, RoundingMode.UNNECESSARY);
            }
        } catch (NumberFormatException e) {
            errors.add("Podaj prawidłową cenę.");
        } catch (ArithmeticException e) {
            errors.add("Cena może mieć maksymalnie dwa miejsca po przecinku.");
        }
        Integer guide = parseOptionalInteger(nrPrzewodnika, "Przewodnik", errors);
        Integer transport = parseOptionalInteger(nrTransportu, "Środek transportu", errors);
        return new DaneWyjazdu(nazwa, cel, start, end, price, opis, poziomTrudnosci,
                guide, transport, errors);
    }

    /** Applies trip rules and verifies that selected database references are valid. */
    private List<String> validateWyjazd(DaneWyjazdu trip) {
        List<String> errors = new ArrayList<>(trip.parseErrors());
        if (trip.nazwa().isBlank() || trip.nazwa().length() > 100) {
            errors.add("Nazwa jest wymagana i może mieć maksymalnie 100 znaków.");
        }
        if (trip.cel().isBlank() || trip.cel().length() > 100) {
            errors.add("Cel jest wymagany i może mieć maksymalnie 100 znaków.");
        }
        if (trip.od() != null && trip.doDnia() != null && trip.doDnia().isBefore(trip.od())) {
            errors.add("Data zakończenia nie może być wcześniejsza niż data rozpoczęcia.");
        }
        if (trip.cena() != null && trip.cena().signum() < 0) {
            errors.add("Cena nie może być ujemna.");
        }
        if (trip.cena() != null && trip.cena().compareTo(MAX_CENA) > 0) {
            errors.add("Cena nie może przekraczać 99 999 999,99 zł.");
        }
        if (trip.opis() != null && trip.opis().length() > 800) {
            errors.add("Opis może mieć maksymalnie 800 znaków.");
        }
        if (!POZIOMY_TRUDNOSCI.contains(trip.poziomTrudnosci())) {
            errors.add("Wybierz poziom trudności wyjazdu.");
        }
        if (trip.nrTransportu() == null) {
            errors.add("Wybierz środek transportu.");
        } else if (!repo.czyIstniejeTransport(trip.nrTransportu())) {
            errors.add("Wybrany środek transportu nie istnieje.");
        }
        if (trip.nrPrzewodnika() != null && trip.doDnia() != null
                && !repo.przewodnikWazny(trip.nrPrzewodnika(), trip.doDnia())) {
            errors.add("Licencja wybranego przewodnika nie obejmuje daty zakończenia wyjazdu.");
        }
        return errors;
    }

    private static LocalDate parseDate(String value, String label, List<String> errors) {
        try {
            if (value.isBlank()) {
                errors.add(label + " jest wymagana.");
                return null;
            }
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            errors.add(label + " ma nieprawidłowy format.");
            return null;
        }
    }

    private static Integer parseOptionalInteger(String value, String label, List<String> errors) {
        if (value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            errors.add("Wybierz prawidłową wartość pola: " + label + ".");
            return null;
        }
    }

    private static String cleanOptional(String value) {
        return value.isBlank() ? null : value.trim();
    }

    private static String tripDatabaseError(DataAccessException exception) {
        return switch (OracleErrorCode.from(exception)) {
            case 1 -> "Nie można zapisać wyjazdu, ponieważ narusza unikalność danych.";
            case 2291 -> "Wybrany przewodnik lub środek transportu nie jest już dostępny. Odśwież formularz.";
            case 2290 -> "Jedna z wprowadzonych wartości nie spełnia wymagań.";
            default -> null;
        };
    }

    private void przygotujPanel(Model model, List<String> errors, String nazwa, String cel,
                                String od, String doDnia, String cena, String opis,
                                String poziomTrudnosci, String nrTransportu,
                                String nrPrzewodnika) {
        model.addAttribute("wyjazdy", repo.findAll());
        model.addAttribute("liczbaUczestnikow", repo.findLiczbaUczestnikowWgWyjazdu());
        model.addAttribute("errors", errors);
        przygotujSlowniki(model);
        ustawFormularz(model, nazwa, cel, od, doDnia, cena, opis, poziomTrudnosci,
                nrTransportu, nrPrzewodnika);
    }

    private void przygotujEdycje(Model model, int nr, Wyjazd wyjazd, List<String> errors,
                                 String nazwa, String cel, String od, String doDnia,
                                 String cena, String opis, String poziomTrudnosci,
                                 String nrTransportu, String nrPrzewodnika) {
        model.addAttribute("wyjazd", wyjazd);
        model.addAttribute("uczestnicy", repo.findUczestnicy(nr));
        model.addAttribute("statusyPlatnosci", repo.findStatusyPlatnosci(nr));
        model.addAttribute("dostepneStatusyPlatnosci", WyjazdRepository.STATUSY_PLATNOSCI);
        model.addAttribute("errors", errors);
        przygotujSlowniki(model);
        ustawFormularz(model, nazwa, cel, od, doDnia, cena, opis,
                poziomTrudnosci, nrTransportu, nrPrzewodnika);
    }

    private void przygotujSlowniki(Model model) {
        model.addAttribute("srodkiTransportu", repo.findSrodkiTransportu());
        model.addAttribute("przewodnicy", repo.findPrzewodnicy());
        model.addAttribute("poziomyTrudnosci", POZIOMY_TRUDNOSCI);
    }

    private static void ustawFormularz(Model model, String nazwa, String cel, String od,
                                       String doDnia, String cena, String opis,
                                       String poziomTrudnosci, String nrTransportu,
                                       String nrPrzewodnika) {
        model.addAttribute("formNazwa", nazwa);
        model.addAttribute("formCel", cel);
        model.addAttribute("formOd", od);
        model.addAttribute("formDoDnia", doDnia);
        model.addAttribute("formCena", cena);
        model.addAttribute("formOpis", opis);
        model.addAttribute("formPoziomTrudnosci", poziomTrudnosci);
        model.addAttribute("formNrTransportu", nrTransportu);
        model.addAttribute("formNrPrzewodnika", nrPrzewodnika);
    }

    private record DaneWyjazdu(String nazwa, String cel, LocalDate od, LocalDate doDnia,
                               BigDecimal cena, String opis, String poziomTrudnosci,
                               Integer nrPrzewodnika, Integer nrTransportu,
                               List<String> parseErrors) {}
}
