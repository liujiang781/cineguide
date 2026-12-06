package com.muyu.cineguide.service;

import com.muyu.cineguide.model.MealItem;
import com.muyu.cineguide.model.SlotBundle;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 给搜索到的餐食排序，打分
 * 单个维度得分 = 命中的用户标签数 ÷ 该维度用户标签数
 * 最终得分 = 七个维度得分之和 ÷ 7
 */
@Service
public class MealRankService {
    public List<MealItem> rank(List<MealItem> candidates, SlotBundle slots){
        SlotBundle query = slots == null
                ? SlotBundle.empty()
                : slots;

        return candidates.stream()
                .map(item -> withSource(item,query))
                //comparingDouble(...)：取每道餐食的 matchScore 作为排序依据，默认从小到大。
                //reversed()：反转规则，改成从大到小。
                .sorted(
                        Comparator.comparingDouble(
                                (MealItem item) -> item.matchScore()
                        ).reversed()
                )
                .toList();

    }

    private MealItem withSource(MealItem item, SlotBundle query) {
        SlotBundle tags = item.slots();

        double total =
                overlap(tags.mealTime(),query.mealTime())
                        + overlap(tags.mood(), query.mood())
                        + overlap(tags.scene(), query.scene())
                        + overlap(tags.healthGoal(), query.healthGoal())
                        + overlap(tags.cuisine(), query.cuisine())
                        + overlap(tags.taste(), query.taste())
                        + overlap(tags.convenience(), query.convenience());


        return new MealItem(
                item.id(),
                item.sourceType(),
                item.ownerUserId(),
                item.name(),
                tags,
                total / 7.0
        );
    }

    //这道餐食的维度标签与该用户提出的要求标签
    private double overlap(
            List<String> itemValues,
            List<String> queryValues) {

        if (queryValues == null || queryValues.isEmpty()) {
            return 0;
        }

        Set<String> itemSet = new HashSet<>(
                itemValues == null ? List.of() : itemValues
        );

        long hits = queryValues.stream()
                .filter(itemSet::contains)
                .count();

        return hits * 1.0 / queryValues.size();
    }

}
