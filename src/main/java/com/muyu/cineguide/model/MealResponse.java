package com.muyu.cineguide.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.muyu.cineguide.enums.SourceMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(fluent = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class MealResponse {
    private Long id;
    private SourceMode sourceType;
    private String name;
    private List<String> mealTime;
    private List<String> mood;
    private List<String> scene;
    private List<String> healthGoal;
    private List<String> cuisine;
    private List<String> taste;
    private List<String> convenience;
    private double matchScore;

    public static MealResponse from(MealItem item) {
        SlotBundle slots = item.slots();
        return new MealResponse(
                item.id(),
                item.sourceType(),
                item.name(),
                slots.mealTime(),
                slots.mood(),
                slots.scene(),
                slots.healthGoal(),
                slots.cuisine(),
                slots.taste(),
                slots.convenience(),
                item.matchScore()
        );
    }

}
