package com.muyu.cineguide.model;

import com.muyu.cineguide.enums.PHASE;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionRow {
    private String id;
    private Long userId;
    private PHASE phase;
    private String slots;
    private String lastRecommendations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
