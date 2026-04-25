package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** Payload for POST /api/admin/leagues/{id}/invites — batch-invite users. */
@Data
public class InviteUsersRequest {

    @NotEmpty(message = "At least one user ID must be provided")
    private List<Long> userIds;
}
