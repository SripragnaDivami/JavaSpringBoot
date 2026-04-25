package com.divami.familyleague.repository;

import com.divami.familyleague.entity.NotificationConfig;
import com.divami.familyleague.entity.enums.SendStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationConfigRepository extends JpaRepository<NotificationConfig, Long> {

    Page<NotificationConfig> findByAdminId(Long adminId, Pageable pageable);

    /** Pending jobs whose scheduled time has arrived — picked up by the scheduler. */
    List<NotificationConfig> findByStatusAndScheduledAtBefore(SendStatus status, LocalDateTime now);
}
