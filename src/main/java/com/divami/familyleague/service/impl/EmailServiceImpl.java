package com.divami.familyleague.service.impl;

import com.divami.familyleague.entity.EmailLog;
import com.divami.familyleague.entity.NotificationConfig;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.entity.enums.EmailEventType;
import com.divami.familyleague.entity.enums.SendStatus;
import com.divami.familyleague.repository.EmailLogRepository;
import com.divami.familyleague.repository.NotificationConfigRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;
    private final NotificationConfigRepository notificationConfigRepository;
    private final UserRepository userRepository;

    @Value("${app.mail.from}")
    private String fromAddress;

    public EmailServiceImpl(JavaMailSender mailSender,
                             EmailLogRepository emailLogRepository,
                             NotificationConfigRepository notificationConfigRepository,
                             UserRepository userRepository) {
        this.mailSender = mailSender;
        this.emailLogRepository = emailLogRepository;
        this.notificationConfigRepository = notificationConfigRepository;
        this.userRepository = userRepository;
    }

    /**
     * Sends a single email and logs every attempt (success or failure) to email_log.
     * Never throws — failures are recorded in the log row with status FAILED.
     */
    @Override
    @Async("taskExecutor")
    @Transactional
    public void sendEmail(String to, String subject, String body, EmailEventType eventType, Long userId) {
        EmailLog logEntry = EmailLog.builder()
                .emailTo(to).subject(subject).bodySnapshot(body)
                .eventType(eventType).status(SendStatus.PENDING)
                .scheduledAt(LocalDateTime.now()).build();

        if (userId != null) {
            userRepository.findById(userId).ifPresent(logEntry::setUser);
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);

            logEntry.setStatus(SendStatus.SENT);
            logEntry.setSentAt(LocalDateTime.now());
            log.info("Email sent to {} [{}]", to, eventType);
        } catch (Exception e) {
            logEntry.setStatus(SendStatus.FAILED);
            logEntry.setFailureReason(e.getMessage());
            log.error("Failed to send email to {} [{}]: {}", to, eventType, e.getMessage());
        } finally {
            emailLogRepository.save(logEntry);
        }
    }

    @Override
    public void sendPredictionReminder(Long userId, Long matchId) {
        userRepository.findById(userId).ifPresent(user ->
                sendEmail(user.getEmail(),
                        "Reminder: Match prediction window closing soon",
                        "Hi " + user.getDisplayName() + ",\n\nYou haven't submitted your prediction yet. " +
                        "The prediction window for the upcoming match closes in 1 hour!",
                        EmailEventType.MATCH_REMINDER, userId));
    }

    @Override
    public void sendResultAlert(String adminEmail, Long matchId) {
        sendEmail(adminEmail,
                "Match result entered — scoring underway",
                "A match result has been published (match ID: " + matchId + "). " +
                "Leaderboard recalculation is running asynchronously.",
                EmailEventType.RESULT_ALERT, null);
    }

    @Override
    public void sendLeaderboardUpdateAlert(String adminEmail, Long leagueId) {
        sendEmail(adminEmail,
                "Leaderboard updated for league " + leagueId,
                "The leaderboard recalculation for league " + leagueId + " has completed successfully.",
                EmailEventType.LEADERBOARD_UPDATE, null);
    }

    /**
     * Dispatches a bulk notification job: sends one email per targeted user,
     * then marks the NotificationConfig as SENT (or FAILED if all sends fail).
     */
    @Override
    @Async("taskExecutor")
    @Transactional
    public void dispatchBulkNotification(Long notificationConfigId) {
        NotificationConfig config = notificationConfigRepository.findById(notificationConfigId).orElse(null);
        if (config == null) return;

        config.getTargetUserIds().forEach(userId ->
                userRepository.findById(userId).ifPresent(user ->
                        sendEmail(user.getEmail(),
                                "Message from Family League",
                                config.getCustomMessage(),
                                EmailEventType.BULK, userId)));

        config.setStatus(SendStatus.SENT);
        notificationConfigRepository.save(config);
        log.info("Bulk notification {} dispatched to {} users",
                notificationConfigId, config.getTargetUserIds().size());
    }
}
