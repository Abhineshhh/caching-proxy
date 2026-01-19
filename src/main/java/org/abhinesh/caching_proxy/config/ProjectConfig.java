package org.abhinesh.caching_proxy.config;

import org.abhinesh.caching_proxy.cache.InMemoryHttpProxy;
import org.abhinesh.caching_proxy.proxy.DirectHttpProxy;
import org.abhinesh.caching_proxy.proxy.HttpProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ProjectConfig {

    @Bean
    HttpProxy httpProxy(){
        return new DirectHttpProxy();
    }

    @Bean
    @Primary
    HttpProxy cacheHttpProxy(HttpProxy proxy){
        return new InMemoryHttpProxy(proxy);
    }
}
