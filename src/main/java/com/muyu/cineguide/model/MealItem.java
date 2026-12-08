package com.muyu.cineguide.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.muyu.cineguide.enums.SourceMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(fluent = true)
@AllArgsConstructor
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class MealItem {
    private Long id;
    private SourceMode sourceType;
    private Long ownerUserId;
    private String name;
    private SlotBundle slots;
    private double matchScore;

    public double matchScore() {
        return matchScore;
    }
}

