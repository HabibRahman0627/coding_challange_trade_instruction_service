package com.example.instructions.storage;

import com.example.instructions.model.CanonicalTrade;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@Slf4j
public class InMemoryTradeStorage {

    private final ConcurrentHashMap<String, CanonicalTrade> storage = new ConcurrentHashMap<>();

    @Getter  // This generates getMaxSize() method
    @Value("${trade.storage.max-size:10000}")
    private int maxSize;

    @Value("${trade.storage.ttl-minutes:60}")
    private int ttlMinutes;

    /**
     * Store a canonical trade
     */
    public void store(CanonicalTrade trade) {
        if (storage.size() >= maxSize) {
            log.warn("Storage capacity reached ({}), removing oldest entries", maxSize);
            evictOldest();
        }

        storage.put(trade.getTradeId(), trade);
        log.debug("Stored trade: {} (total: {})", trade.getTradeId(), storage.size());
    }

    /**
     * Retrieve a trade by ID
     */
    public Optional<CanonicalTrade> retrieve(String tradeId) {
        return Optional.ofNullable(storage.get(tradeId));
    }

    /**
     * Get all trades
     */
    public List<CanonicalTrade> getAll() {
        return new ArrayList<>(storage.values());
    }

    /**
     * Get current storage size
     */
    public int size() {
        return storage.size();
    }

    /**
     * Get maximum storage capacity
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Clear all trades
     */
    public void clear() {
        storage.clear();
        log.info("Storage cleared");
    }

    /**
     * Evict oldest entries when capacity is reached
     */
    private void evictOldest() {
        storage.entrySet().stream()
                .sorted((e1, e2) -> e1.getValue().getProcessedAt().compareTo(e2.getValue().getProcessedAt()))
                .limit(maxSize / 10) // Remove 10% of oldest
                .forEach(entry -> storage.remove(entry.getKey()));
    }

    /**
     * Scheduled cleanup of expired entries
     */
    @Scheduled(fixedRateString = "${trade.storage.cleanup-interval:300000}") // Default 5 minutes
    public void cleanupExpired() {
        LocalDateTime expiryTime = LocalDateTime.now().minusMinutes(ttlMinutes);

        List<String> expiredIds = storage.entrySet().stream()
                .filter(entry -> entry.getValue().getProcessedAt().isBefore(expiryTime))
                .map(java.util.Map.Entry::getKey).collect(Collectors.toList());

        expiredIds.forEach(storage::remove);

        if (!expiredIds.isEmpty()) {
            log.info("Cleaned up {} expired trades", expiredIds.size());
        }
    }
}