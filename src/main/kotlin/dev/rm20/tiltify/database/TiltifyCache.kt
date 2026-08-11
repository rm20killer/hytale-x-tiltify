package dev.rm20.tiltify.database

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit


/**
 * Cache system in case for database issue to prevent multiple rewards.
 *
 * @constructor
 * @property maxCacheSize the max cache size
 * @param cleanupIntervalMinutes the cleanup interval minutes
 */
class TiltifyCache(
    private val maxCacheSize: Int = 10_000,
    cleanupIntervalMinutes: Long = 30
) {
    private val processedIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    init {
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate({
            if (processedIds.size > maxCacheSize) {
                processedIds.clear()
            }
        }, cleanupIntervalMinutes, cleanupIntervalMinutes, TimeUnit.MINUTES)
    }

    /**
     * Atomically tries to record the donation ID.
     *
     * @return true if it's NEW, false if it was ALREADY processed.
     * @param donationId the donation id
     */
    fun markIfNew(donationId: String): Boolean {
        if (donationId.isBlank()) return false
        return processedIds.add(donationId)
    }

    fun clear() {
        processedIds.clear()
    }
}