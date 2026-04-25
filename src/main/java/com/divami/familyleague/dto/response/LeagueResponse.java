package com.divami.familyleague.dto.response;

import com.divami.familyleague.entity.enums.LeagueStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** Response body for league listing and detail endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeagueResponse {

    private Long id;
    private Long sportId;
    private String sportName;
    private String name;
    private String season;
    private String description;
    private LeagueStatus status;
    private Integer totalTeams;
    private LocalDateTime createdAt;

    /** Participating teams — populated only in detail responses. */
    private List<TeamResponse> teams;
}
