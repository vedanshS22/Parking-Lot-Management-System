package com.smartparking.scheduler;

import com.smartparking.cache.AvailabilityCacheService;
import com.smartparking.domain.enums.SpotType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically invalidates availability cache so read replicas stay near real-time.
 */
@Component
public class AvailabilityRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(AvailabilityRefreshJob.class);

    private final AvailabilityCacheService availabilityCacheService;

    public AvailabilityRefreshJob(AvailabilityCacheService availabilityCacheService) {
        this.availabilityCacheService = availabilityCacheService;
    }

    @Scheduled(fixedDelayString = "${parking.scheduler.availability-refresh-ms:120000}")
    public void refreshAvailabilityCache() {
        availabilityCacheService.invalidateAll();
        log.debug("Availability cache invalidated for types: {}", (Object[]) SpotType.values());
    }
}
