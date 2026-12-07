package com.muyu.cineguide.model;

import com.muyu.cineguide.enums.ACTION;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FeedbackRow {

    private Long id;
    private Long userId;
    private String sessionId;
    private Long messageId;
    private ACTION action;
    private String reason;
    private LocalDateTime createdAt;
}
