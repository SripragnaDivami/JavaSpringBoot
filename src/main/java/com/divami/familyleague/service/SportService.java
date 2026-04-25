package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.CreateSportRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.SportResponse;
import org.springframework.data.domain.Pageable;

/**
 * Admin-only service for managing sports master data.
 * Sports cannot be deleted once teams or leagues reference them.
 */
public interface SportService {

    /** Creates a new sport. Throws DuplicateResourceException if name already exists. */
    SportResponse createSport(CreateSportRequest request);

    /** Updates name/description of an existing sport. */
    SportResponse updateSport(Long id, CreateSportRequest request);

    /** Returns a paginated list of all active sports. */
    PagedResponse<SportResponse> getAllSports(Pageable pageable);

    SportResponse getSportById(Long id);
}
