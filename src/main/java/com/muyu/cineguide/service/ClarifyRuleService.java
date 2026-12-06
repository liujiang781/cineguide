package com.muyu.cineguide.service;

import com.muyu.cineguide.model.SlotBundle;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 澄清
 */
@Service
public class ClarifyRuleService {

    public List<String> missingSlots(SlotBundle slots){
        SlotBundle safeSlots = slots == null
                ? SlotBundle.empty()
                : slots;

        List<String> missing = new ArrayList<>();

        if (safeSlots.mealTime().isEmpty()){
            missing.add("mealTime");
        }

        boolean hashPreference =
                !safeSlots.cuisine().isEmpty()
                || !safeSlots.taste().isEmpty()
                || !safeSlots.scene().isEmpty()
                || !safeSlots.convenience().isEmpty();

        if (safeSlots.healthGoal().isEmpty() && !hashPreference){
            missing.add("healthGoal");
        }

        return missing;
    }

    public String fallbackQuestion(List<String> missingSlots){
        if (missingSlots.contains("mealTime")){
            return "这顿想吃早餐、午餐还是晚餐？";
        }

        if (missingSlots.contains("healthGoal")){
            return "这顿有什么口味偏好，或者想清淡、高蛋白一些？";
        }

        throw new IllegalArgumentException("没有缺失槽位，无需追问");
    }
}
