package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response body for team-related endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponse {

    private Long id;
    private Long sportId;
    private String sportName;
    private String name;
    private String shortCode;
    private String logoUrl;
    private Boolean isActive;
}
