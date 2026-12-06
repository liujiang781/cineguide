package com.muyu.cineguide.service;

import com.muyu.cineguide.model.SlotBundle;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 合并槽位:
 * 本轮非空就覆盖，本轮为空就保留历史。
 */
@Service
public class SlotMergeService {

    public SlotBundle merge(SlotBundle history, SlotBundle current){
        SlotBundle safeHistory = history == null
                ? SlotBundle.empty()
                : history;

        SlotBundle safeCurrent = current == null
                ? SlotBundle.empty()
                : current;

        return new SlotBundle(
                choose(safeHistory.mealTime(), safeCurrent.mealTime()),
                choose(safeHistory.mood(), safeCurrent.mood()),
                choose(safeHistory.scene(), safeCurrent.scene()),
                choose(safeHistory.healthGoal(), safeCurrent.healthGoal()),
                choose(safeHistory.cuisine(), safeCurrent.cuisine()),
                choose(safeHistory.taste(), safeCurrent.taste()),
                choose(safeHistory.convenience(), safeCurrent.convenience())
        );
    }

    private List<String> choose(
            List<String> history,
            List<String> current) {
        return current == null || current.isEmpty()
                ? history
                : current;
    }

}
