package bdbt.config;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// udostępnia wszystkim widokom informację, czy użytkownik jest zalogowany
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("loggedIn")
    public boolean loggedIn(Principal principal) {
        return principal != null;
    }
}