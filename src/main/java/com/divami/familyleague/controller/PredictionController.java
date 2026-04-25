package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.*;
import com.divami.familyleague.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Predictions", description = "Submit and view match and league predictions")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    // ---- Match predictions ----

    @PostMapping("/matches/{id}/prediction")
    @Operation(summary = "Submit match prediction (winner, toss, POTM)")
    public ResponseEntity<ApiResponse<MatchPredictionResponse>> submitMatchPrediction(
            @PathVariable Long id,
            @RequestBody MatchPredictionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(predictionService.submitMatchPrediction(id, request, userDetails.getUsername())));
    }

    @PutMapping("/matches/{id}/prediction")
    @Operation(summary = "Update match prediction — only before lock time")
    public ResponseEntity<ApiResponse<MatchPredictionResponse>> updateMatchPrediction(
            @PathVariable Long id,
            @RequestBody MatchPredictionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.updateMatchPrediction(id, request, userDetails.getUsername())));
    }

    @GetMapping("/matches/{id}/prediction/me")
    @Operation(summary = "View my own prediction for a match")
    public ResponseEntity<ApiResponse<MatchPredictionResponse>> getMyMatchPrediction(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.getMyMatchPrediction(id, userDetails.getUsername())));
    }

    @GetMapping("/matches/{id}/predictions")
    @Operation(summary = "All users' predictions — only visible after lock")
    public ResponseEntity<ApiResponse<PagedResponse<MatchPredictionResponse>>> getAllMatchPredictions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.getAllMatchPredictions(id, PageRequest.of(page, size))));
    }

    // ---- League predictions ----

    @PostMapping("/leagues/{id}/prediction")
    @Operation(summary = "Submit full standings prediction (rank all teams)")
    public ResponseEntity<ApiResponse<LeaguePredictionResponse>> submitLeaguePrediction(
            @PathVariable Long id,
            @RequestBody LeaguePredictionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(predictionService.submitLeaguePrediction(id, request, userDetails.getUsername())));
    }

    @PutMapping("/leagues/{id}/prediction")
    @Operation(summary = "Update league prediction — only before 4-hour lock")
    public ResponseEntity<ApiResponse<LeaguePredictionResponse>> updateLeaguePrediction(
            @PathVariable Long id,
            @RequestBody LeaguePredictionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.updateLeaguePrediction(id, request, userDetails.getUsername())));
    }

    @GetMapping("/leagues/{id}/prediction/me")
    @Operation(summary = "My league-level prediction")
    public ResponseEntity<ApiResponse<LeaguePredictionResponse>> getMyLeaguePrediction(
            @PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.getMyLeaguePrediction(id, userDetails.getUsername())));
    }

    @GetMapping("/leagues/{id}/predictions")
    @Operation(summary = "All users' league predictions — only after lock")
    public ResponseEntity<ApiResponse<PagedResponse<LeaguePredictionResponse>>> getAllLeaguePredictions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                predictionService.getAllLeaguePredictions(id, PageRequest.of(page, size))));
    }
}
