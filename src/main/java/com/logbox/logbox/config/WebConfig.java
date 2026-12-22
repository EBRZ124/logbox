package com.logbox.logbox.config;

import com.logbox.logbox.storage.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves /images/** from two places: the uploads folder first (images added through the admin forms),
 * then the built-in src/main/resources/static/images folder. Same URLs either way, so nothing else in
 * the app needs to know where an image physically lives.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final ImageStorageService imageStorage;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations(imageStorage.imagesLocation(), "classpath:/static/images/");
    }
}
