package bdbt.config;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Adds the signed-in state to every MVC view model. */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("loggedIn")
    @SuppressWarnings("unused")
    public boolean loggedIn(Principal principal) {
        return principal != null;
    }
}