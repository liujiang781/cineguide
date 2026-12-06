package com.muyu.cineguide.controller;

import com.muyu.cineguide.constants.DietConstants;
import com.muyu.cineguide.model.MealRequest;
import com.muyu.cineguide.model.MealResponse;
import com.muyu.cineguide.service.MealService;
import org.springframework.web.bind.annotation.*;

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
    public List<MealResponse> findPublic(){
        return mealService.findPublic().stream().map(MealResponse::from).toList();
    }


    /*
    删除个人餐食
     */
    @DeleteMapping("/personal/{mealId}")
    public void deletePersonal(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId, @PathVariable Long mealId){
       mealService.deletePersonalMeal(userId, mealId);
    }


    /*
    更新个人餐食
     */
    @PutMapping("/personal/{mealId}")
    public MealResponse updatePersonal(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId, @PathVariable Long mealId, @RequestBody MealRequest request){
        return MealResponse.from(mealService.updatePersonalMeal(userId,mealId,request));
    }


    /*
      添加个人餐食
     */
    @PostMapping("/personal")
    public MealResponse createPersonal(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId, @RequestBody MealRequest request){
        return MealResponse.from(mealService.createPersonalMeal(userId, request));
    }

}
