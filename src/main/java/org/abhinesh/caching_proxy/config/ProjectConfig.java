package org.abhinesh.caching_proxy.config;

import org.abhinesh.caching_proxy.proxy.DirectHttpProxy;
import org.abhinesh.caching_proxy.proxy.HttpProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectConfig {

    @Bean
    HttpProxy httpProxy(){
        return new DirectHttpProxy();
    }
}
