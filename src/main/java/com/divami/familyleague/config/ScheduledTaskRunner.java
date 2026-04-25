package com.divami.familyleague.config;

import com.divami.familyleague.entity.Match;
import com.divami.familyleague.entity.enums.MemberStatus;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.EmailService;
import com.divami.familyleague.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled background jobs for the Family League platform.
 *
 * Jobs:
 * 1. lockDuePredictions      — runs every minute; locks predictions for matches whose
 *                              predictionLockAt has passed.
 * 2. sendPredictionReminders — runs every 15 minutes; emails users who haven't predicted
 *                              for a match that closes within the next 2 hours.
 * 3. processNotifications    — runs every minute; dispatches due bulk notification jobs.
 */
@Component
public class ScheduledTaskRunner {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskRunner.class);

    private final MatchRepository matchRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final LeagueMemberRepository leagueMemberRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public ScheduledTaskRunner(MatchRepository matchRepository,
                                MatchPredictionRepository matchPredictionRepository,
                                LeagueMemberRepository leagueMemberRepository,
                                EmailService emailService,
                                NotificationService notificationService) {
        this.matchRepository = matchRepository;
        this.matchPredictionRepository = matchPredictionRepository;
        this.leagueMemberRepository = leagueMemberRepository;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }

    /**
     * Locks match predictions for all matches whose prediction window has closed.
     * Runs every minute. Uses a batch UPDATE query so it stays efficient even with many predictions.
     */
    @Scheduled(fixedDelayString = "${app.scheduler.lock-delay-ms:60000}")
    @Transactional
    public void lockDuePredictions() {
        List<Match> dueMatches = matchRepository.findMatchesDueForLock(LocalDateTime.now());
        if (!dueMatches.isEmpty()) {
            dueMatches.forEach(match -> {
                int locked = matchPredictionRepository.lockAllForMatch(match.getId());
                log.info("Locked {} predictions for match {}", locked, match.getId());
            });
        }
    }

    /**
     * Sends reminder emails to league members who haven't predicted for matches closing soon.
     * "Soon" = prediction window closes within the next 2 hours.
     * Runs every 15 minutes.
     */
    @Scheduled(fixedDelayString = "${app.scheduler.reminder-delay-ms:900000}")
    @Transactional(readOnly = true)
    public void sendPredictionReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoHoursFromNow = now.plusHours(2);

        List<Match> soonToLockMatches = matchRepository.findAll().stream()
                .filter(m -> m.getPredictionLockAt() != null
                        && m.getPredictionLockAt().isAfter(now)
                        && m.getPredictionLockAt().isBefore(twoHoursFromNow)
                        && m.getDeletedAt() == null)
                .toList();

        soonToLockMatches.forEach(match ->
                leagueMemberRepository.findByLeagueIdAndStatus(
                        match.getLeague().getId(), MemberStatus.ACTIVE).forEach(member -> {
                    boolean hasPredicted = matchPredictionRepository
                            .findByMatchIdAndUserId(match.getId(), member.getUser().getId())
                            .isPresent();
                    if (!hasPredicted) {
                        emailService.sendPredictionReminder(member.getUser().getId(), match.getId());
                    }
                }));
    }

    /** Dispatches any pending bulk notification jobs whose scheduled time has arrived. Runs every minute. */
    @Scheduled(fixedDelayString = "${app.scheduler.notification-delay-ms:60000}")
    public void processNotifications() {
        notificationService.processPendingNotifications();
    }
}
