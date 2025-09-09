/*package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.config.EnableHypermediaSupport;
import org.springframework.hateoas.config.HypermediaWebClientConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableHypermediaSupport(type = EnableHypermediaSupport.HypermediaType.HAL)
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public HypermediaWebClientConfigurer hypermediaWebMvcConfigurer() {
        HypermediaWebClientConfigurer hypermediaWebClientConfigurer = new HypermediaWebClientConfigurer();
        return hypermediaWebClientConfigurer;
    }
}*/