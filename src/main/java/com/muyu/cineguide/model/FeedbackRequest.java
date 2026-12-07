package com.muyu.cineguide.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.muyu.cineguide.enums.ACTION;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(fluent = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class FeedbackRequest {

    private String sessionId;
    private Long messageId;
    private ACTION action;
    private Integer acting;
    private String reason;
}
