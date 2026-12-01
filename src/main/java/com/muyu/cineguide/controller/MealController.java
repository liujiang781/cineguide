package com.muyu.cineguide.controller;

import com.muyu.cineguide.constants.DietConstants;
import com.muyu.cineguide.model.MealItem;
import com.muyu.cineguide.model.MealResponse;
import com.muyu.cineguide.service.MealService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RequestMapping("/api/v1/diet/meals")
@RestController
public class MealController {
    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    /*
      查找个人餐食
     */
    @GetMapping("/personal")
    public List<MealResponse> findPersonal(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId){
        return mealService.findPersonalMeals(userId).stream().map(MealResponse::from).toList();
    }

    /*
    查找公共餐食
     */
    @GetMapping("/public")
    private List<MealResponse> findPublic(){
        List<MealItem> lists = mealService.findPublic();
        List<MealResponse> results = new ArrayList<>();

        for(MealItem list : lists){
            MealResponse res = MealResponse.from(list);
            results.add(res);
        }

        return results;
    }



    /*
      添加个人餐食
     */

}
