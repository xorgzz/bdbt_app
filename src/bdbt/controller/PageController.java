package bdbt.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        // zalogowany admin trafia do panelu, zwykły użytkownik od razu do postów
        if (authentication != null) {
            return hasAdminRole(authentication) ? "redirect:/panel" : "redirect:/posty";
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // panel dostępny tylko dla administratora; zwykły użytkownik jest przekierowywany do postów
    @GetMapping("/panel")
    public String panel(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/posty";
        }
        model.addAttribute("user", authentication.getName());
        return "panel";
    }

    @GetMapping("/teapot")
    public String teapot() {
        throw new org.springframework.web.server.ResponseStatusException(
        org.springframework.http.HttpStatus.I_AM_A_TEAPOT);
    }

    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
