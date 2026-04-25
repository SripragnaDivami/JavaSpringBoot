package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.BulkNotificationRequest;
import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.UserProfileResponse;
import com.divami.familyleague.entity.NotificationConfig;
import com.divami.familyleague.entity.enums.EmailEventType;
import com.divami.familyleague.entity.enums.SendStatus;
import com.divami.familyleague.repository.EmailLogRepository;
import com.divami.familyleague.service.NotificationService;
import com.divami.familyleague.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/** Admin notification and email log endpoints. All require ROLE_ADMIN. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Notifications & Emails", description = "Bulk messaging and email audit log")
public class AdminNotificationController {

    private final NotificationService notificationService;
    private final UserService userService;
    private final EmailLogRepository emailLogRepository;

    public AdminNotificationController(NotificationService notificationService,
                                        UserService userService,
                                        EmailLogRepository emailLogRepository) {
        this.notificationService = notificationService;
        this.userService = userService;
        this.emailLogRepository = emailLogRepository;
    }

    @PostMapping("/notifications")
    @Operation(summary = "Create a bulk notification job targeting selected users")
    public ResponseEntity<ApiResponse<NotificationConfig>> createNotification(
            @Valid @RequestBody BulkNotificationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(notificationService.createNotification(request, userDetails.getUsername())));
    }

    @GetMapping("/notifications")
    @Operation(summary = "List all notification configs")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationConfig>>> getNotifications(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getNotifications(userDetails.getUsername(),
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/emails")
    @Operation(summary = "View full email log (paginated, filterable by status/event type)")
    public ResponseEntity<ApiResponse<?>> getEmailLog(
            @RequestParam(required = false) SendStatus status,
            @RequestParam(required = false) EmailEventType eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                emailLogRepository.findWithFilters(status, eventType,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @GetMapping("/users")
    @Operation(summary = "List all users for notification targeting")
    public ResponseEntity<ApiResponse<PagedResponse<UserProfileResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.getAllUsers(PageRequest.of(page, size, Sort.by("username")))));
    }
}
