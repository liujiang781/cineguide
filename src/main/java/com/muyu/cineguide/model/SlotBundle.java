package com.muyu.cineguide.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(fluent = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class SlotBundle {
    private List<String> mealTime;
    private List<String> mood;
    private List<String> scene;
    private List<String> healthGoal;
    private List<String> cuisine;
    private List<String> taste;
    private List<String> convenience;

    public SlotBundle(List<String> mealTime, List<String> mood, List<String> scene, List<String> healthGoal, List<String> cuisine, List<String> taste, List<String> convenience) {
        this.mealTime = normalize(mealTime);
        this.mood = normalize(mood);
        this.scene = normalize(scene);
        this.healthGoal = normalize(healthGoal);
        this.cuisine = normalize(cuisine);
        this.taste = normalize(taste);
        this.convenience = normalize(convenience);
    }

    public static SlotBundle empty() {
        return new SlotBundle(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    public boolean isEmpty() {
        return mealTime.isEmpty()
                && mood.isEmpty()
                && scene.isEmpty()
                && healthGoal.isEmpty()
                && cuisine.isEmpty()
                && taste.isEmpty()
                && convenience.isEmpty();
    }

    private static List<String> normalize(List<String> values) {
        if (values == null) {
            return List.of();
        }

        // 将values集合转为流，开始流式处理
        return values.stream()
                // 过滤：剔除null，剔除空串/全空格、制表符的空白字符串
                .filter(value -> value != null && !value.isBlank())
                // 对每个字符串去除首尾空格
                .map(String::trim)
                // 去重，保留不重复的元素
                .distinct()
                // 收集处理后的结果为List（Java16+，返回不可变集合）
                .toList();

    }
}