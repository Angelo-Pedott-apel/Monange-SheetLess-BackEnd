package monange.budget.infrastructure.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class AnalyticsCacheInvalidationService {

    private final CacheManager cacheManager;

    public AnalyticsCacheInvalidationService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    // Example event listener - adjust to your project's TransactionCreatedEvent class
    @EventListener
    public void onTransactionChanged(Object evt) { // replace Object with your concrete event
        // ideally event contains groupId; if not, clear all analytics caches
        log.info("Invalidating analytics caches due to transaction change event: {}", evt);
        evictAll();
    }

    public void evictAll() {
        var caches = cacheManager.getCacheNames();
        caches.forEach(name -> {
            var cache = cacheManager.getCache(name);
            if (cache != null) cache.clear();
        });
    }
}

