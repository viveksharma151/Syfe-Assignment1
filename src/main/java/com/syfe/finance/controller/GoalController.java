package com.syfe.finance.controller;

import com.syfe.finance.dto.GoalRequest;
import com.syfe.finance.dto.GoalResponse;
import com.syfe.finance.entity.User;
import com.syfe.finance.service.GoalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Savings Goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping
    @Operation(summary = "Create a savings goal")
    public ResponseEntity<GoalResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.create(user, request));
    }

    @GetMapping
    @Operation(summary = "List all savings goals")
    public ResponseEntity<List<GoalResponse>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(goalService.getAll(user));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get savings goal by id")
    public ResponseEntity<GoalResponse> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(goalService.getById(user, id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a savings goal")
    public ResponseEntity<GoalResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.ok(goalService.update(user, id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a savings goal")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        goalService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
