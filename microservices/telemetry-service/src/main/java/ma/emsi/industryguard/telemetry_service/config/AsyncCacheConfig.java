package ma.emsi.industryguard.telemetry_service.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import ma.emsi.industryguard.telemetry_service.repository.TelemetryBatchRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Duration;

@Configuration
@EnableAsync
@EnableCaching
public class AsyncCacheConfig {

    @Bean
    ThreadPoolTaskExecutor telemetryExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(20);
        executor.setThreadNamePrefix("telemetry-");
        return executor;
    }

    @Bean
    CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("sensors");
        manager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(5)).maximumSize(10_000));
        return manager;
    }

    @Bean
    ApplicationRunner failInterruptedImports(TelemetryBatchRepository batches) {
        return args -> batches.failInterrupted();
    }
}
