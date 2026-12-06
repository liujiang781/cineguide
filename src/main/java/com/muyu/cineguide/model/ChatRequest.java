package com.muyu.cineguide.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.muyu.cineguide.enums.SourceMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(fluent = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class ChatRequest {
    private String message;
    private String sessionId;
    private SourceMode sourceMode;
}
