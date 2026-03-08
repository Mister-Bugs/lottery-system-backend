package com.misterbugs.engineer.lottery.dto;

import jakarta.validation.constraints.NotNull;

public record DrawRequest(
        @NotNull Long activityId,
        String operator
) {}
