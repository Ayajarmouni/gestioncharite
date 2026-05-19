package ma.emsi.gestioncharite.controllers;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

@Controller
public class LangController {

    private final LocaleResolver localeResolver;

    public LangController(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @GetMapping("/lang")
    public String changeLang(@RequestParam("lang") String lang,
                             @RequestParam(value = "redirect", defaultValue = "/") String redirect,
                             HttpServletRequest request,
                             HttpServletResponse response) {

        Locale locale = switch (lang) {
            case "ar" -> new Locale("ar");
            case "fr" -> Locale.FRENCH;
            default   -> Locale.FRENCH;
        };

        localeResolver.setLocale(request, response, locale);
        return "redirect:" + redirect;  // redirige vers /login, /home, etc.
    }
}