package com.group5.movietheater.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        // Create ObjectMapper for JSON serialization
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        objectMapper.registerModule(new JavaTimeModule());

        // Create custom JSON serializer
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        // Default cache configuration - Further optimized for memory usage
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(15)) // Default TTL: 15 minutes (reduced from 30 minutes)
                .prefixCacheNameWith("movietheater:")
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
                .disableCachingNullValues();

        // Specific cache configurations - Aggressively optimized for memory
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Showtime caches - Shorter TTL for high-traffic data
        cacheConfigurations.put("showtimes:movie", defaultConfig.entryTtl(Duration.ofMinutes(20)));      // Reduced from 30m to 20m
        cacheConfigurations.put("showtimes:dates", defaultConfig.entryTtl(Duration.ofMinutes(10)));      // Reduced from 15m to 10m
        cacheConfigurations.put("showtimes:details", defaultConfig.entryTtl(Duration.ofMinutes(5)));     // Reduced from 10m to 5m
        
        // Movie caches - Optimized based on update frequency
        cacheConfigurations.put("movies:upcoming", defaultConfig.entryTtl(Duration.ofMinutes(30)));      // Reduced from 45m to 30m
        cacheConfigurations.put("movies:search", defaultConfig.entryTtl(Duration.ofMinutes(10)));        // Reduced from 20m to 10m - High variation cache
        cacheConfigurations.put("movies:detail", defaultConfig.entryTtl(Duration.ofMinutes(45)));        // Reduced from 1h to 45m
        cacheConfigurations.put("movies:all", defaultConfig.entryTtl(Duration.ofMinutes(10)));           // Reduced from 15m to 10m
        

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware()
                .build();
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new CustomCacheErrorHandler();
    }
}
