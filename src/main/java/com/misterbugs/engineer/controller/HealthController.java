package com.misterbugs.engineer.controller;

import com.misterbugs.engineer.common.ApiResponse;
import com.misterbugs.engineer.dto.HealthDTO;
import com.misterbugs.engineer.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health")
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @Operation(summary = "Health check", description = "Returns backend health status")
    @GetMapping
    public ApiResponse<HealthDTO> health() {
        return ApiResponse.ok("service is healthy", healthService.getHealth());
    }
}
