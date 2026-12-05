package br.ufes.model.usuario.internal;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Fotos de perfil enviadas pelo computador: ficam na pasta "uploads/avatars"
// (na pasta onde a aplicação é executada) e são servidas em /uploads/avatars/...
@Configuration
public class ArquivosConfig implements WebMvcConfigurer {

    public static final String PASTA_AVATARES = "uploads/avatars";
    public static final String URL_AVATARES = "/uploads/avatars/";
    public static final long TAMANHO_MAXIMO_FOTO = 2 * 1024 * 1024;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String local = Paths.get(PASTA_AVATARES).toAbsolutePath().normalize().toUri().toString();

        registry.addResourceHandler(URL_AVATARES + "**")
                .addResourceLocations(local.endsWith("/") ? local : local + "/");
    }
}
