package com.muyu.cineguide.model;

import com.muyu.cineguide.enums.INTENT;
import lombok.Data;

@Data
public class IntentResult {
    private INTENT intent;
    private SlotBundle slots;
}
