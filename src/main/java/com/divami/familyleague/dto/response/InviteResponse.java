package com.divami.familyleague.dto.response;

import com.divami.familyleague.entity.enums.InviteStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Response body for invite listing and response endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteResponse {

    private Long id;
    private Long leagueId;
    private String leagueName;
    private Long invitedByUserId;
    private String invitedByUsername;
    private InviteStatus status;
    private LocalDateTime invitedAt;
    private LocalDateTime respondedAt;
}
