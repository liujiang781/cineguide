package com.muyu.cineguide.service;

import com.muyu.cineguide.enums.SourceMode;
import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.mapper.MealMapper;
import com.muyu.cineguide.model.*;
import com.muyu.cineguide.util.JsonService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class MealService {

    private final MealMapper mealMapper;
    private final JsonService jsonService;
    private final SlotOptionService slotOptionService;

    public MealService(MealMapper mealMapper, JsonService jsonService, SlotOptionService slotOptionService) {
        this.mealMapper = mealMapper;
        this.jsonService = jsonService;
        this.slotOptionService = slotOptionService;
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

    public MealItem createPersonalMeal(Long userId, MealRequest request) {
        if(request == null || request.name() == null || request.name().isBlank()){
            throw new DietException("餐食名称不能为空");
        }

        SlotBundle slots = request.toSlots();
        if (slots.mealTime().isEmpty()){
            throw new DietException("至少选择一个用餐时间标签");
        }
        Map<String, List<String>> options = slotOptionService.findAllOptions();
        slotOptionService.validate(slots,options);

        MealItemRow row = toRow(null, SourceMode.PERSONAL, userId, request);
        mealMapper.createPersonal(row);
        return toMealItem(row);
    }

    private MealItemRow toRow(Long id, SourceMode sourceMode, Long ownerUserId, MealRequest request) {
        SlotBundle slots = request.toSlots();
        MealItemRow row = new MealItemRow();
        row.setId(id);
        row.setSourceType(sourceMode.name());
        row.setOwnerUserId(ownerUserId);
        row.setName(request.name().trim());
        row.setMealTime(jsonService.toJsonArray(slots.mealTime()));
        row.setMood(jsonService.toJsonArray(slots.mood()));
        row.setScene(jsonService.toJsonArray(slots.scene()));
        row.setHealthGoal(jsonService.toJsonArray(slots.healthGoal()));
        row.setCuisine(jsonService.toJsonArray(slots.cuisine()));
        row.setTaste(jsonService.toJsonArray(slots.taste()));
        row.setConvenience(jsonService.toJsonArray(slots.convenience()));
        return row;
    }

    public void deletePersonalMeal(Long userId, Long mealId) {
        int delete = mealMapper.deletePersonalMeal(userId,mealId);
        if(delete == 0){
            throw new DietException("个人餐食不存在或无权限删除");
        }
    }

    public MealItem updatePersonalMeal(Long userId, Long mealId, MealRequest request) {
        if(request == null || request.name() == null || request.name().isBlank()){
            throw new DietException("餐食名称不能为空");
        }

        SlotBundle slots = request.toSlots();
        if (slots.mealTime().isEmpty()){
            throw new DietException("至少选择一个用餐时间标签");
        }

        MealItemRow row = toRow(mealId, SourceMode.PERSONAL,userId,request);
        int update = mealMapper.updatePersonalMeal(row);
        if (update == 0){
            throw new DietException("个人餐食不存在或无权修改");
        }
        return toMealItem(mealMapper.findPersonalById(mealId,userId));
    }

    public List<MealItem> search(SourceMode sourceMode, Long userId, SlotBundle slots){
        if (sourceMode == null){
            throw new DietException("请选择个人库/公共库");
        }
        if (sourceMode == SourceMode.PERSONAL && userId == null ){
            throw new DietException("查询个人餐食必须提供userID");
        }

        SlotBundle safeSlots = slots == null
                ? SlotBundle.empty()
                : slots;

        List<MealItemRow> rows = mealMapper.search(
                sourceMode,
                userId,
                jsonService.toJsonArray(safeSlots.mealTime()),
                jsonService.toJsonArray(safeSlots.mood()),
                jsonService.toJsonArray(safeSlots.scene()),
                jsonService.toJsonArray(safeSlots.healthGoal()),
                jsonService.toJsonArray(safeSlots.cuisine()),
                jsonService.toJsonArray(safeSlots.taste()),
                jsonService.toJsonArray(safeSlots.convenience())
        );

        return rows.stream()
                .map(this::toMealItem)
                .toList();
    }

}
