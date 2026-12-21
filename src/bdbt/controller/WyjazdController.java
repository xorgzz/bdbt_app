package bdbt.controller;


import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import bdbt.model.Wyjazd;
import bdbt.repository.WyjazdRepository;
import bdbt.repository.WyjazdRepository.WynikZapisu;
import org.springframework.format.annotation.DateTimeFormat;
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
    public String lista(Model model) {
        model.addAttribute("wyjazdy", repo.findAll());
        return "wyjazdy";
    }

    /** Przygotowuje panel zarządzania wyjazdami. */
    @GetMapping("/admin/wyjazdy")
    public String panelAdmina(Model model) {
        model.addAttribute("wyjazdy", repo.findAll());
        return "admin/wyjazdy";
    }

    /** Wyświetla formularz edycji wskazanego wyjazdu albo wraca do panelu, gdy go nie ma. */
    @GetMapping("/admin/wyjazdy/{nr}/edytuj")
    public String formularzEdycji(@PathVariable int nr, Model model,
                                   RedirectAttributes redirect) {
        return repo.findByNr(nr)
                .map(wyjazd -> {
                    model.addAttribute("wyjazd", wyjazd);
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
            model.addAttribute("errors", errors);
            return "admin/wyjazdy";
        }

        repo.dodaj(nazwa.trim(), cel.trim(), od, doDnia, cena);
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
