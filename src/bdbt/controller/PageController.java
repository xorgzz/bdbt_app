package bdbt.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PageController {

    /** Routes signed-in users to the appropriate page based on their role. */
    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null) {
            return hasAdminRole(authentication) ? "redirect:/panel" : "redirect:/posty";
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Restricts the panel view to administrators and redirects other users to posts. */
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
        throw new ResponseStatusException(HttpStatusCode.valueOf(418));
    }

    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
