package com.muyu.cineguide.model;

import com.muyu.cineguide.enums.TraceStatus;
import lombok.Data;

import java.util.List;

@Data
public class TraceContext {
    String traceId;
    String sessionId;
    Long userId;
    Long startAtNanos;
    List<TraceEvent> events;
    TraceStatus status;
    String errorMessage;

}
