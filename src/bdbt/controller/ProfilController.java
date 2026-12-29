package bdbt.controller;

import bdbt.dao.UzytkownikDao;
import bdbt.model.Uzytkownik;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Allows a signed-in user to manage their own climber profile. */
@Controller
public class ProfilController {

    private static final Set<String> VALID_CLIMBING_LEVELS = Set.of(
            "początkujący", "średni", "zaawansowany");

    private final UzytkownikDao dao;

    public ProfilController(UzytkownikDao dao) {
        this.dao = dao;
    }

    @GetMapping("/profil")
    public String editForm(Principal principal, Model model) {
        Uzytkownik user = findCurrentUser(principal);
        populateForm(model, user.ranga(), user.nrPolisyNnw(),
                user.poziomZaawansowania(), List.of());
        return "profil";
    }

    /** Validates and saves the signed-in user's climbing-profile details. */
    @PostMapping("/profil")
    public String update(
            @RequestParam(defaultValue = "") String nrPolisyNnw,
            @RequestParam(defaultValue = "") String poziomZaawansowania,
            Principal principal,
            Model model,
            RedirectAttributes redirect
    ) {
        String cleanedPolisa = nrPolisyNnw.isBlank() ? null : nrPolisyNnw.trim();
        String cleanedPoziom = poziomZaawansowania.trim();

        List<String> errors = new ArrayList<>();
        if (!VALID_CLIMBING_LEVELS.contains(cleanedPoziom)) {
            errors.add("Wybierz poprawny poziom zaawansowania.");
        }
        if (cleanedPolisa != null && cleanedPolisa.length() > 30) {
            errors.add("Numer polisy NNW może mieć maks. 30 znaków.");
        }

        if (!errors.isEmpty()) {
            Uzytkownik user = findCurrentUser(principal);
            populateForm(model, user.ranga(), cleanedPolisa, cleanedPoziom, errors);
            return "profil";
        }

        if (dao.saveClimberProfile(
                principal.getName(), cleanedPolisa, cleanedPoziom) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirect.addFlashAttribute("komunikat", "Zaktualizowano dane wspinaczkowe.");
        return "redirect:/profil";
    }

    private Uzytkownik findCurrentUser(Principal principal) {
        return dao.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateForm(Model model, String ranga, String nrPolisyNnw,
                              String poziomZaawansowania, List<String> errors) {
        model.addAttribute("ranga", ranga == null ? "nowicjusz" : ranga);
        model.addAttribute("nrPolisyNnw", nrPolisyNnw == null ? "" : nrPolisyNnw);
        model.addAttribute("poziomZaawansowania",
                poziomZaawansowania == null ? "" : poziomZaawansowania);
        model.addAttribute("errors", errors);
    }
}
