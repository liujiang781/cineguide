package com.muyu.cineguide.model;


import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(fluent = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class ChatResponse {
    private String sessionId;
    private Long messageId;
    private String traceId;
    private String speechText;
    private List<MealResponse> meals;


    public ChatResponse(
            String sessionId,
            String speechText,
            List<MealResponse> meals
    ) {
        this.sessionId = sessionId;
        this.speechText = speechText;
        this.meals = meals;
    }
}
