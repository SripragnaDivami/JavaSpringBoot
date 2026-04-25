package com.divami.familyleague.repository;

import com.divami.familyleague.entity.EmailLog;
import com.divami.familyleague.entity.enums.EmailEventType;
import com.divami.familyleague.entity.enums.SendStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    /** Filterable paginated email log for admin (GET /api/admin/emails). */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:eventType IS NULL OR e.eventType = :eventType)")
    Page<EmailLog> findWithFilters(@Param("status") SendStatus status,
                                   @Param("eventType") EmailEventType eventType,
                                   Pageable pageable);
}
