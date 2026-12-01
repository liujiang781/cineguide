package com.muyu.cineguide.service;

import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.mapper.SlotOptionMapper;
import com.muyu.cineguide.model.SlotBundle;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    /*
    校验所以合法标签
     */
    public void validate(SlotBundle slots) {

        Map<String , List<String>> options = findAllOptions();
        validateSlot("mealTime",slots.mealTime(),options);
        validateSlot("mood", slots.mood(), options);
        validateSlot("scene", slots.scene(), options);
        validateSlot("healthGoal", slots.healthGoal(), options);
        validateSlot("cuisine", slots.cuisine(), options);
        validateSlot("taste", slots.taste(), options);
        validateSlot("convenience", slots.convenience(), options);
    }

    /*
    单个槽位校验
     */
    public void validateSlot(String slotName, List<String> values, Map<String, List<String>> options){
        if(values == null || values.isEmpty()){
            return ;
        }

        Set<String> allowed = Set.copyOf(options.getOrDefault(slotName,List.of()));

        for(String value : values){
            if(!allowed.contains(value)){
                throw new DietException("非法槽位标签："+slotName+"="+value);
            }
        }
    }
}
