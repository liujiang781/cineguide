package com.muyu.cineguide.service;

import com.muyu.cineguide.mapper.SlotOptionMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SlotOptionService {
    private final SlotOptionMapper slotOptionMapper;

    private static final List<String> SOLT_NAMES = List.of(
            "mealTime", "mood", "scene", "healthGoal", "cuisine", "taste", "convenience"
    );

    public SlotOptionService(SlotOptionMapper slotOptionMapper) {
        this.slotOptionMapper = slotOptionMapper;
    }

    public Map<String, List<String>> findAllOptions(){
        Map<String ,List<String>> result = new LinkedHashMap<>();

        for( String slotName : SOLT_NAMES){
            result.put(slotName,slotOptionMapper.findSlotOptions(slotName));
        }
        return result;
    }
}
