package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.CreateSportRequest;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.SportResponse;
import com.divami.familyleague.entity.Sport;
import com.divami.familyleague.exception.DuplicateResourceException;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.SportRepository;
import com.divami.familyleague.service.SportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@Transactional
public class SportServiceImpl implements SportService {

    private final SportRepository sportRepository;

    public SportServiceImpl(SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    @Override
    public SportResponse createSport(CreateSportRequest request) {
        if (sportRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Sport already exists: " + request.getName());
        }
        Sport sport = Sport.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .build();
        return toResponse(sportRepository.save(sport));
    }

    @Override
    public SportResponse updateSport(Long id, CreateSportRequest request) {
        Sport sport = sportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sport", id));
        sport.setName(request.getName());
        sport.setDescription(request.getDescription());
        return toResponse(sportRepository.save(sport));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SportResponse> getAllSports(Pageable pageable) {
        Page<Sport> page = sportRepository.findByIsActiveTrue(pageable);
        return PagedResponse.<SportResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SportResponse getSportById(Long id) {
        return toResponse(sportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sport", id)));
    }

    private SportResponse toResponse(Sport sport) {
        return SportResponse.builder()
                .id(sport.getId())
                .name(sport.getName())
                .description(sport.getDescription())
                .isActive(sport.getIsActive())
                .build();
    }
}
