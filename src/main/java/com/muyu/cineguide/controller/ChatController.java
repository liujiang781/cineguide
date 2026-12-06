package com.muyu.cineguide.controller;

import com.muyu.cineguide.constants.DietConstants;
import com.muyu.cineguide.model.ChatRequest;
import com.muyu.cineguide.model.ChatResponse;
import com.muyu.cineguide.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/diet/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId, @RequestBody ChatRequest request){
        return chatService.chat(userId,request);
    }

}
