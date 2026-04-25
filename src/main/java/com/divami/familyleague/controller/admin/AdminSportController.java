package com.divami.familyleague.controller.admin;

import com.divami.familyleague.dto.request.CreateSportRequest;
import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.PagedResponse;
import com.divami.familyleague.dto.response.SportResponse;
import com.divami.familyleague.service.SportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/sports")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Sports", description = "Manage sport categories")
public class AdminSportController {

    private final SportService sportService;

    public AdminSportController(SportService sportService) {
        this.sportService = sportService;
    }

    @PostMapping
    @Operation(summary = "Create a new sport")
    public ResponseEntity<ApiResponse<SportResponse>> createSport(@Valid @RequestBody CreateSportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(sportService.createSport(request)));
    }

    @GetMapping
    @Operation(summary = "List all active sports (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<SportResponse>>> getAllSports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                sportService.getAllSports(PageRequest.of(page, size, Sort.by("name")))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a sport by ID")
    public ResponseEntity<ApiResponse<SportResponse>> getSportById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(sportService.getSportById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update sport name/description")
    public ResponseEntity<ApiResponse<SportResponse>> updateSport(
            @PathVariable Long id, @Valid @RequestBody CreateSportRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(sportService.updateSport(id, request)));
    }
}
