package ma.emsi.gestioncharite.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebConfig — configuration MVC générale.
 *
 * ⚠️  Les beans localeResolver() et localeChangeInterceptor() ont été SUPPRIMÉS ici
 *     car ils sont déjà définis dans LocaleConfig.java.
 *     Avoir deux @Bean du même type causait un conflit au démarrage de Spring.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Ajoutez ici d'autres configurations MVC si nécessaire
    // (ex: CORS, resource handlers, message converters, etc.)

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}