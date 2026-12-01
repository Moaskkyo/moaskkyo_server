package com.moaskkyo.server.global.config;

import com.moaskkyo.server.global.storage.MainImageProperties;
import com.moaskkyo.server.global.storage.MainImageStorage;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(MainImageProperties.class)
public class WebConfig implements WebMvcConfigurer {

    private final MainImageProperties mainImageProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(mainImageProperties.directory()).toAbsolutePath().toString().replace('\\', '/');
        registry.addResourceHandler(MainImageStorage.URL_PREFIX + "**")
                .addResourceLocations("file:" + location + "/", "classpath:/main-images/");
    }
}
