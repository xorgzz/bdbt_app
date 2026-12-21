package bdbt.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Principal principal) {
        // zalogowany użytkownik od razu trafia do panelu
        if (principal != null) {
            return "redirect:/panel";
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // przykładowa strona chroniona logowaniem
    @GetMapping("/panel")
    public String panel(Principal principal, Model model) {
        model.addAttribute("user", principal.getName());
        return "panel";
    }

    @GetMapping("/teapot")
    public String teapot() {
        throw new org.springframework.web.server.ResponseStatusException(
        org.springframework.http.HttpStatus.I_AM_A_TEAPOT);
    }
}