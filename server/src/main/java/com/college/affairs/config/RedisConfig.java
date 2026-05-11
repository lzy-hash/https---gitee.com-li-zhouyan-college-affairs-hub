package com.college.affairs.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Redis配置
 */
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        
        // 使用StringRedisSerializer序列化key
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // 使用GenericJackson2JsonRedisSerializer序列化value
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        
        template.afterPropertiesSet();
        return template;
    }

    /**
     * Redis工具类
     */
    public static class RedisUtils {

        private final RedisTemplate<String, Object> redisTemplate;

        public RedisUtils(RedisTemplate<String, Object> redisTemplate) {
            this.redisTemplate = redisTemplate;
        }

        public void set(String key, Object value) {
            redisTemplate.opsForValue().set(key, value);
        }

        public void set(String key, Object value, Duration duration) {
            redisTemplate.opsForValue().set(key, value, duration);
        }

        public <T> T get(String key, Class<T> clazz) {
            Object value = redisTemplate.opsForValue().get(key);
            return value != null ? clazz.cast(value) : null;
        }

        public Boolean delete(String key) {
            return redisTemplate.delete(key);
        }

        public Boolean hasKey(String key) {
            return redisTemplate.hasKey(key);
        }

        public void expire(String key, Duration duration) {
            redisTemplate.expire(key, duration);
        }
    }
}
