package com.smartparking.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Placeholder for cancelling stale holds / abandoned ACTIVE tickets (Phase 3+).
 */
@Component
public class ExpiredTicketCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredTicketCleanupJob.class);

    @Scheduled(cron = "${parking.scheduler.expired-ticket-cron:0 0 2 * * *}")
    public void cleanupExpiredTickets() {
        log.debug("ExpiredTicketCleanupJob executed — no-op until reservation/expiry rules are defined");
    }
}
