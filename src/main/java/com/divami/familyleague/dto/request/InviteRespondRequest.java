package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Payload for PUT /api/invites/{id}/respond — accept or decline a league invite. */
@Data
public class InviteRespondRequest {

    /** True = accept the invite; false = decline it. */
    @NotNull(message = "Accept/decline decision is required")
    private Boolean accept;
}
