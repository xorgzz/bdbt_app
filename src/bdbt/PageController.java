package bdbt;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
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
}