package com.muyu.cineguide.model;

import com.muyu.cineguide.enums.INTENT;
import com.muyu.cineguide.enums.ROLE;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionMessageRow {
    private Long id;
    private String sessionId;
    private ROLE role;
    private String content;
    private INTENT intent;
    private String agentTraceId;
    private LocalDateTime createdAt;
}
