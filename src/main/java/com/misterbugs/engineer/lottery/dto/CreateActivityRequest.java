package com.misterbugs.engineer.lottery.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record CreateActivityRequest(
        @NotBlank String activityCode,
        @NotBlank String name,
        String roundLabel,
        @NotBlank String prizeConfigJson,
        String ruleConfigJson,
        LocalDateTime startTime,
        LocalDateTime endTime
) {}
