package com.muyu.cineguide.controller;

import com.muyu.cineguide.constants.DietConstants;
import com.muyu.cineguide.model.FeedbackRequest;
import com.muyu.cineguide.service.FeedbackService;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/diet/feedback")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public void feedback(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId, @RequestBody FeedbackRequest request){
        feedbackService.feedback(userId, request);
    }

}
