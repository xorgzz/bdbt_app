package bdbt.config;

import bdbt.util.OracleErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Resolves safe MVC responses for database failures not handled by a form controller. */
@Configuration(proxyBeanMethods = false)
public class DatabaseExceptionResolver implements WebMvcConfigurer, HandlerExceptionResolver {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseExceptionResolver.class);
    private static final String GENERIC_ERROR =
            "Po naszej stronie wystąpił problem. Spróbuj ponownie za chwilę.";

    @Override
    public void extendHandlerExceptionResolvers(
            List<HandlerExceptionResolver> exceptionResolvers) {
        exceptionResolvers.add(this);
    }

    @Override
    public ModelAndView resolveException(HttpServletRequest request,
                                         HttpServletResponse response,
                                         Object handler,
                                         Exception exception) {
        if (!(exception instanceof DataAccessException dataAccessException)) {
            return null;
        }

        int oracleCode = OracleErrorCode.from(dataAccessException);
        HttpStatus status;
        String message;

        switch (oracleCode) {
            case 1 -> {
                status = HttpStatus.CONFLICT;
                message = "Wprowadzone dane kolidują z istniejącymi danymi. Sprawdź formularz.";
                LOGGER.warn("Database unique constraint violation (Oracle error {}).", oracleCode);
            }
            case 2292 -> {
                status = HttpStatus.CONFLICT;
                message = "Nie można usunąć tego rekordu, ponieważ jest powiązany z innymi danymi.";
                LOGGER.warn("Database relationship constraint violation (Oracle error {}).", oracleCode);
            }
            case 2291 -> {
                status = HttpStatus.CONFLICT;
                message = "Wybrany powiązany rekord nie jest już dostępny. Odśwież formularz.";
                LOGGER.warn("Database reference constraint violation (Oracle error {}).", oracleCode);
            }
            case 2290 -> {
                status = HttpStatus.BAD_REQUEST;
                message = "Wprowadzone dane nie spełniają wymagań.";
                LOGGER.warn("Database check constraint violation (Oracle error {}).", oracleCode);
            }
            default -> {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
                message = GENERIC_ERROR;
                LOGGER.error("Unhandled database access error.", dataAccessException);
            }
        }

        ModelAndView result = new ModelAndView("error");
        result.setStatus(status);
        result.addObject("status", status.value());
        result.addObject("databaseErrorMessage", message);
        return result;
    }
}
