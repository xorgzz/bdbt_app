package bdbt.controller;


import java.security.Principal;

import bdbt.repository.WyjazdRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WyjazdController {
    private final WyjazdRepository repo;

    public WyjazdController(WyjazdRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/wyjazdy")
    public String lista(Model model) {
        model.addAttribute("wyjazdy", repo.findAll());
        return "wyjazdy";
    }

    @PostMapping("/wyjazdy/{nr}/zapisz")
    public String zapisz(@PathVariable int nr, Principal principal) {
        repo.zapisz(nr, principal.getName());
        return "redirect:/wyjazdy";
    }

    @PostMapping("/admin/wyjazdy/{nr}/usun")
    public String usun(@PathVariable int nr) {
        repo.usun(nr);
        return "redirect:/wyjazdy";
    }
}
