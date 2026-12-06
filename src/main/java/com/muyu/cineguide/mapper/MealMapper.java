package com.muyu.cineguide.mapper;

import com.muyu.cineguide.enums.SourceMode;
import com.muyu.cineguide.model.MealItemRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MealMapper {

    List<MealItemRow> findPersonalMeals(Long userId);

    List<MealItemRow> findPublicMeals();

    int createPersonal(MealItemRow row);

    int deletePersonalMeal(Long userId, Long mealId);

    int updatePersonalMeal(MealItemRow row);

    MealItemRow findPersonalById(Long mealId, Long userId);

    List<MealItemRow> search(
            @Param("sourceMode") SourceMode sourceMode,
            @Param("userId") Long userId,
            @Param("mealTimeJson") String mealTimeJson,
            @Param("moodJson") String moodJson,
            @Param("sceneJson") String sceneJson,
            @Param("healthGoalJson") String healthGoalJson,
            @Param("cuisineJson") String cuisineJson,
            @Param("tasteJson") String tasteJson,
            @Param("convenienceJson") String convenienceJson
    );
}
