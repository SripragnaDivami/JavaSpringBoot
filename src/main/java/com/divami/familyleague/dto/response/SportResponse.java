package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response body for sport-related endpoints. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SportResponse {

    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
}
