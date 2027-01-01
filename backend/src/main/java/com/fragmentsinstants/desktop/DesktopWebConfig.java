package com.fragmentsinstants.desktop;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/** Version empaquetée : l'API reste sous /api, et tout le reste sert les pages Angular. */
@Configuration
@Profile("desktop")
public class DesktopWebConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api",
                HandlerTypePredicate.forBasePackage("com.fragmentsinstants.infrastructure.web"));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(0) // après une mise à jour, le navigateur prend les nouveaux fichiers
                .resourceChain(true)
                .addResolver(new AngularRouteResolver());
    }

    /** Recharger /tasks doit ouvrir l'application : une page inconnue du serveur reçoit index.html. */
    private static class AngularRouteResolver extends PathResourceResolver {
        @Override
        protected Resource getResource(String path, Resource location) throws IOException {
            Resource file = super.getResource(path, location);
            if (file != null) {
                return file;
            }
            boolean isApi = path.equals("api") || path.startsWith("api/");
            boolean isFile = path.contains(".");
            return isApi || isFile ? null : super.getResource("index.html", location);
        }
    }
}
