package com.misterbugs.engineer.dto;

public record HealthDTO(
        String status,
        String service,
        String timestamp
) {
}
