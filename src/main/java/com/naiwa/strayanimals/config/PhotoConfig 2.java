package com.naiwa.strayanimals.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Shows the saved photos under /uploads/. */
@Configuration
public class PhotoConfig implements WebMvcConfigurer {

    private final Path folder;

    public PhotoConfig(@Value("${app.photo-folder}") Path folder) {
        this.folder = folder.toAbsolutePath();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + folder + "/");
    }
}
