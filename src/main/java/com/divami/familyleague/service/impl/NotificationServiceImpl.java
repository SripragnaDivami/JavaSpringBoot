package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.BulkNotificationRequest;
import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.entity.League;
import com.divami.familyleague.entity.NotificationConfig;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.entity.enums.SendStatus;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.LeagueRepository;
import com.divami.familyleague.repository.NotificationConfigRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.service.EmailService;
import com.divami.familyleague.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationConfigRepository notificationConfigRepository;
    private final UserRepository userRepository;
    private final LeagueRepository leagueRepository;
    private final EmailService emailService;

    public NotificationServiceImpl(NotificationConfigRepository notificationConfigRepository,
                                    UserRepository userRepository,
                                    LeagueRepository leagueRepository,
                                    EmailService emailService) {
        this.notificationConfigRepository = notificationConfigRepository;
        this.userRepository = userRepository;
        this.leagueRepository = leagueRepository;
        this.emailService = emailService;
    }

    @Override
    public NotificationConfig createNotification(BulkNotificationRequest request, String adminUsername) {
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + adminUsername));

        NotificationConfig config = NotificationConfig.builder()
                .admin(admin)
                .eventType(request.getEventType())
                .customMessage(request.getCustomMessage())
                .targetUserIds(request.getTargetUserIds())
                .scheduledAt(request.getScheduledAt())
                .status(SendStatus.PENDING)
                .build();

        if (request.getLeagueId() != null) {
            League league = leagueRepository.findById(request.getLeagueId())
                    .orElseThrow(() -> new ResourceNotFoundException("League", request.getLeagueId()));
            config.setLeague(league);
        }

        return notificationConfigRepository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationConfig> getNotifications(String adminUsername, Pageable pageable) {
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + adminUsername));

        Page<NotificationConfig> page = notificationConfigRepository.findByAdminId(admin.getId(), pageable);
        return PagedResponse.<NotificationConfig>builder()
                .content(page.getContent())
                .currentPage(page.getNumber()).pageSize(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .last(page.isLast()).build();
    }

    /**
     * Called by the scheduler every minute.
     * Finds all PENDING notification jobs with scheduledAt <= now and dispatches them.
     */
    @Override
    public void processPendingNotifications() {
        List<NotificationConfig> dueJobs = notificationConfigRepository
                .findByStatusAndScheduledAtBefore(SendStatus.PENDING, LocalDateTime.now());

        dueJobs.forEach(config -> {
            log.info("Dispatching notification job: {}", config.getId());
            emailService.dispatchBulkNotification(config.getId());
        });
    }
}
