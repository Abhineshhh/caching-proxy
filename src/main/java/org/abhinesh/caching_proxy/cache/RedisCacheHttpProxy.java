package org.abhinesh.caching_proxy.cache;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.abhinesh.caching_proxy.proxy.HttpProxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

public class RedisCacheHttpProxy implements HttpProxy {

    private static final Logger LOGGER = LoggerFactory.getLogger(RedisCacheHttpProxy.class);

    @Value("${cache.duration.seconds}")
    private long cacheDurationSeconds;

    private final HttpProxy delegate;
    private final RedisTemplate<String, HttpResponse<byte []>> cache;

    public RedisCacheHttpProxy(HttpProxy delegate, RedisConnectionFactory factory) {
        this.delegate = delegate;
        this.cache = new RedisTemplate<>();
        this.cache.setConnectionFactory(factory);
        this.cache.afterPropertiesSet();
    }

    @Override
    public HttpResponse<byte[]> get(String url) throws IOException, InterruptedException {
        LOGGER.info("Getting response for {} ",url);
        HttpResponse<byte []> response = getFromCache(url);
        boolean cached = response != null;
        if (response != null){
            LOGGER.info("Cache hit of redis for {}",url);
        } else {
            LOGGER.info("Cache miss of redis for {}", url);
            response = delegate.get(url);
            putIntoCache(url,response);
        }
        return new CachedHttpResponse<>(response, cached);
    }

    private HttpResponse<byte []> getFromCache(String url){
        return cache.opsForValue().get(url);
    }

    private void putIntoCache(String url, HttpResponse<byte []> response){
        cache.opsForValue().set(url,new MaterialHttpResponse<>(response), Duration.ofSeconds(cacheDurationSeconds));
    }

    @Override
    public void clear() {
        LOGGER.info("Clearing Redis cache");
        cache.getConnectionFactory().getConnection().serverCommands().flushDb();
        LOGGER.info("Redis cache cleared successfully");
    }
}
