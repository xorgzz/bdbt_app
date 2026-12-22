package bdbt.controller;

import bdbt.model.Wyjazd;
import bdbt.repository.WyjazdRepository;
import bdbt.repository.WyjazdRepository.WynikZapisu;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WyjazdController {

    private final WyjazdRepository repo;

    public WyjazdController(WyjazdRepository repo) {
        this.repo = repo;
    }

    /** Wyświetla użytkownikowi aktualną listę dostępnych wyjazdów. */
    @GetMapping("/wyjazdy")
    public String lista(Model model, Principal principal, Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("wyjazdy", repo.findAll());
        model.addAttribute("zapisaneWyjazdy", repo.findZapisaneWyjazdy(principal.getName()));
        model.addAttribute("isAdmin", isAdmin);
        return "wyjazdy";
    }

    /** Przygotowuje panel zarządzania wyjazdami. */
    @GetMapping("/admin/wyjazdy")
    public String panelAdmina(Model model) {
        model.addAttribute("wyjazdy", repo.findAll());
        model.addAttribute("liczbaUczestnikow", repo.findLiczbaUczestnikowWgWyjazdu());
        return "admin/wyjazdy";
    }

    /** Wyświetla formularz edycji wskazanego wyjazdu oraz listę jego uczestników. */
    @GetMapping("/admin/wyjazdy/{nr}/edytuj")
    public String formularzEdycji(@PathVariable int nr, Model model,
                                   RedirectAttributes redirect) {
        return repo.findByNr(nr)
                .map(wyjazd -> {
                    model.addAttribute("wyjazd", wyjazd);
                    model.addAttribute("uczestnicy", repo.findUczestnicy(nr));
                    return "admin/edytuj-wyjazd";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
                    return "redirect:/admin/wyjazdy";
                });
    }

    /** Waliduje dane formularza i dodaje nowy wyjazd. */
    @PostMapping("/admin/wyjazdy")
    public String dodaj(@RequestParam String nazwa, @RequestParam String cel,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDnia,
                        @RequestParam BigDecimal cena, Model model) {
        List<String> errors = walidujWyjazd(nazwa, cel, od, doDnia, cena);
        if (!errors.isEmpty()) {
            model.addAttribute("wyjazdy", repo.findAll());
            model.addAttribute("liczbaUczestnikow", repo.findLiczbaUczestnikowWgWyjazdu());
            model.addAttribute("errors", errors);
            return "admin/wyjazdy";
        }

        if (!repo.dodaj(nazwa.trim(), cel.trim(), od, doDnia, cena)) {
            model.addAttribute("wyjazdy", repo.findAll());
            model.addAttribute("liczbaUczestnikow", repo.findLiczbaUczestnikowWgWyjazdu());
            model.addAttribute("errors", List.of("Brak środków transportu w bazie danych (tabela Srodki_Transportu)."));
            return "admin/wyjazdy";
        }
        return "redirect:/admin/wyjazdy";
    }

    /** Waliduje i zapisuje zmiany istniejącego wyjazdu. */
    @PostMapping("/admin/wyjazdy/{nr}")
    public String edytuj(@PathVariable int nr,
                         @RequestParam String nazwa,
                         @RequestParam String cel,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDnia,
                         @RequestParam BigDecimal cena, Model model,
                         RedirectAttributes redirect) {
        List<String> errors = walidujWyjazd(nazwa, cel, od, doDnia, cena);
        if (!errors.isEmpty()) {
            model.addAttribute("wyjazd", new Wyjazd(nr, nazwa, cel, od, doDnia, cena));
            model.addAttribute("uczestnicy", repo.findUczestnicy(nr));
            model.addAttribute("errors", errors);
            return "admin/edytuj-wyjazd";
        }

        if (!repo.aktualizuj(nr, nazwa.trim(), cel.trim(), od, doDnia, cena)) {
            redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
        }
        return "redirect:/admin/wyjazdy";
    }

    /** Rejestruje zalogowanego użytkownika na wyjeździe i przekazuje wynik do widoku. */
    @PostMapping("/wyjazdy/{nr}/zapisz")
    public String zapisz(@PathVariable int nr, Principal principal,
                         RedirectAttributes redirect) {
        WynikZapisu wynik = repo.zapisz(nr, principal.getName());
        switch (wynik) {
            case ZAPISANO -> redirect.addFlashAttribute("komunikat", "Zapisano na wyjazd.");
            case JUZ_ZAPISANY -> redirect.addFlashAttribute("komunikat", "Jesteś już zapisany na ten wyjazd.");
            case BRAK_WYJAZDU -> redirect.addFlashAttribute("komunikat", "Nie znaleziono wyjazdu.");
        }
        return "redirect:/wyjazdy";
    }

    /** Wypisuje zalogowanego użytkownika z wyjazdu i przekazuje wynik do widoku. */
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

    /** Usuwa wskazanego użytkownika z listy uczestników wyjazdu i wraca na podstronę wyjazdu. */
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

    /** Usuwa wyjazd wraz z jego zapisami uczestników. */
    @PostMapping("/admin/wyjazdy/{nr}/usun")
    public String usun(@PathVariable int nr) {
        repo.usun(nr);
        return "redirect:/admin/wyjazdy";
    }

    /** Zbiera błędy walidacji wspólne dla dodawania i edycji wyjazdu. */
    private List<String> walidujWyjazd(String nazwa, String cel, LocalDate od,
                                       LocalDate doDnia, BigDecimal cena) {
        List<String> errors = new ArrayList<>();
        if (nazwa.isBlank() || nazwa.length() > 100) {
            errors.add("Nazwa jest wymagana i może mieć maksymalnie 100 znaków.");
        }
        if (cel.isBlank() || cel.length() > 100) {
            errors.add("Cel jest wymagany i może mieć maksymalnie 100 znaków.");
        }
        if (doDnia.isBefore(od)) {
            errors.add("Data zakończenia nie może być wcześniejsza niż data rozpoczęcia.");
        }
        if (cena.signum() < 0) {
            errors.add("Cena nie może być ujemna.");
        }
        return errors;
    }
}
