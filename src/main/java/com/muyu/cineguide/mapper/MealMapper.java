package com.muyu.cineguide.mapper;

import com.muyu.cineguide.model.MealItem;
import com.muyu.cineguide.model.MealItemRow;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MealMapper {

    List<MealItemRow> findPersonalMeals(Long userId);

    List<MealItemRow> findPublicMeals();

    int createPersonal(MealItemRow row);
}
