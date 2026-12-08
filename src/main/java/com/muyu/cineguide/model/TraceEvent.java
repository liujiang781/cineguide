package com.muyu.cineguide.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDateTime;

public record TraceEvent(
        int stepOrder,
        String eventType,
        String phase,
        JsonNode input,
        JsonNode output,
        long elapsedMs,
        LocalDateTime createdAt,
        String agentName,
        String modelName,
        Long latencyMs,
        Long inputTokens,
        Long outputTokens,
        Long totalTokens,
        String errorMessage
) {
    // 普通业务事件仍使用原来的七个参数。
    public TraceEvent(
            int stepOrder,
            String eventType,
            String phase,
            JsonNode input,
            JsonNode output,
            long elapsedMs,
            LocalDateTime createdAt
    ) {
        this(
                stepOrder, eventType, phase,
                input, output, elapsedMs, createdAt,
                null, null, null, null, null, null, null
        );
    }
}