package com.github.pigeon.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class SpaWebConfiguration implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
        registry.addViewController("/login").setViewName("forward:/index.html");
        registry.addViewController("/auth/verify").setViewName("forward:/index.html");
        registry.addViewController("/slot/{slotName}").setViewName("forward:/index.html");
        registry.addViewController("/audit-log").setViewName("forward:/index.html");
    }
}
