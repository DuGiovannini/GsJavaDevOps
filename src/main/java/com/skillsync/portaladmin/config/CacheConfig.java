package com.skillsync.portaladmin.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Configuração de Cache usando Caffeine
 * Implementação customizada que funciona com Spring Boot 3.x
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // Criar um CacheManager simples com suporte a Caffeine
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        
        // Criar cache para lista de dicas com configuração Caffeine
        Cache listaDicasCache = new CaffeineBasedCache("listaDicas", 
                Caffeine.newBuilder()
                        .expireAfterWrite(10, TimeUnit.MINUTES)
                        .maximumSize(100)
                        .recordStats()
                        .build());
        
        cacheManager.setCaches(Arrays.asList(listaDicasCache));
        return cacheManager;
    }

    /**
     * Implementação de Cache baseada em Caffeine
     */
    private static class CaffeineBasedCache implements Cache {
        private final String name;
        private final com.github.benmanes.caffeine.cache.Cache<Object, Object> caffeineCache;

        public CaffeineBasedCache(String name, com.github.benmanes.caffeine.cache.Cache<Object, Object> caffeineCache) {
            this.name = name;
            this.caffeineCache = caffeineCache;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Object getNativeCache() {
            return caffeineCache;
        }

        @Override
        public ValueWrapper get(Object key) {
            Object value = caffeineCache.getIfPresent(key);
            return value != null ? () -> value : null;
        }

        @Override
        public <T> T get(Object key, Class<T> type) {
            Object value = caffeineCache.getIfPresent(key);
            if (value != null && type != null && !type.isInstance(value)) {
                throw new IllegalStateException("Cached value is not of required type [" + type.getName() + "]: " + value);
            }
            return type != null ? type.cast(value) : (T) value;
        }

        @Override
        public <T> T get(Object key, java.util.concurrent.Callable<T> valueLoader) {
            try {
                return (T) caffeineCache.get(key, k -> {
                    try {
                        return valueLoader.call();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            } catch (Exception e) {
                throw new org.springframework.cache.Cache.ValueRetrievalException(key, valueLoader, e);
            }
        }

        @Override
        public void put(Object key, Object value) {
            caffeineCache.put(key, value);
        }

        @Override
        public void evict(Object key) {
            caffeineCache.invalidate(key);
        }

        @Override
        public void clear() {
            caffeineCache.invalidateAll();
        }
    }
}

