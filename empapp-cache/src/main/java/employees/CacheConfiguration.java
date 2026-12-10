package employees;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
public class CacheConfiguration {

    @Bean
    public ReactiveRedisTemplate<Long, EmployeeDto> reactiveRedisTemplate(ReactiveRedisConnectionFactory connectionFactory) {
        JsonMapper objectMapper = JsonMapper.builder().build();
        RedisSerializer<EmployeeDto> redisSerializer = new JacksonJsonRedisSerializer<>(objectMapper, EmployeeDto.class);
        RedisSerializationContext<Long, EmployeeDto> context = RedisSerializationContext
                .<Long, EmployeeDto>newSerializationContext(RedisSerializer.string())
                .key(new GenericToStringSerializer<>(Long.class))
                .hashKey(new JacksonJsonRedisSerializer<>(Long.class))
                .value(redisSerializer)
                .hashValue(redisSerializer)
                .build();
        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }

}
