package com.muyu.cineguide.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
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
public class MealRequest {
    /** 名称 */
    private String name;
    /** 用餐时间集合 */
    private List<String> mealTime;
    /** 心情状态集合 */
    private List<String> mood;
    /** 用餐场景集合 */
    private List<String> scene;
    /** 健康目标集合 */
    private List<String> healthGoal;
    /** 菜系集合 */
    private List<String> cuisine;
    /** 口味偏好集合 */
    private List<String> taste;
    /** 便捷程度偏好集合 */
    private List<String> convenience;

    public SlotBundle toSlots() {
        return new SlotBundle(
                mealTime,mood,scene,healthGoal,cuisine,taste,convenience
        );
    }
}
