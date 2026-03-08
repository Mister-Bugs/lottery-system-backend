package com.misterbugs.engineer.lottery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ImportUserRecordRequest(
        @NotEmpty @Valid List<Item> items
) {
    public record Item(
            Long activityId,
            String ticketId,
            String userId,
            String userName,
            String sourceType,
            String sourceId,
            String sourceTime,
            String extraJson
    ) {}
}
