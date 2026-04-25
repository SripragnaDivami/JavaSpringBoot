package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Result details embedded in match responses and returned from result endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResultResponse {

    private Long id;
    private Long matchId;
    private Long winningTeamId;
    private String winningTeamName;
    private Long tossWinnerTeamId;
    private String tossWinnerTeamName;
    private Long playerOfMatchId;
    private String playerOfMatchName;
    private Boolean isTie;
    private String resultNotes;
    private LocalDateTime resultDeclaredAt;
    private Boolean isVerified;
}
