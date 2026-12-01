package com.muyu.cineguide.service;

import com.muyu.cineguide.enums.SourceMode;
import com.muyu.cineguide.mapper.MealMapper;
import com.muyu.cineguide.model.MealItem;
import com.muyu.cineguide.model.MealItemRow;
import com.muyu.cineguide.model.SlotBundle;
import com.muyu.cineguide.util.JsonService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MealService {

    private final MealMapper mealMapper;

    private final JsonService jsonService;

    public MealService(MealMapper mealMapper, JsonService jsonService) {
        this.mealMapper = mealMapper;
        this.jsonService = jsonService;
    }

    public List<MealItem> findPersonalMeals(Long userId){
        List<MealItemRow> rows = mealMapper.findPersonalMeals(userId);
        List<MealItem> items = new ArrayList<>();
        for(MealItemRow row : rows){
            //每一行记录转换成业务对象
            MealItem item = toMealItem(row);
            items.add(item);
        }

        return items;
    }

    public List<MealItem> findPublic(){
        List<MealItemRow> rows = mealMapper.findPublicMeals();

        List<MealItem> items = new ArrayList<>();

        for( MealItemRow row : rows){
            MealItem item = toMealItem(row);
            items.add(item);
        }

        return items;
    }


    private MealItem toMealItem(MealItemRow row) {
        if (row == null) {
            return null;
        }
        SlotBundle slots = new SlotBundle(
                jsonService.fromJsonArray(row.getMealTime()),
                jsonService.fromJsonArray(row.getMood()),
                jsonService.fromJsonArray(row.getScene()),
                jsonService.fromJsonArray(row.getHealthGoal()),
                jsonService.fromJsonArray(row.getCuisine()),
                jsonService.fromJsonArray(row.getTaste()),
                jsonService.fromJsonArray(row.getConvenience())
        );
        return new MealItem(
                row.getId(),
                SourceMode.valueOf(row.getSourceType()),
                row.getOwnerUserId(),
                row.getName(),
                slots,
                0
        );
    }

}
