package com.muyu.cineguide.controller;


import com.muyu.cineguide.constants.DietConstants;
import com.muyu.cineguide.model.RequestTraceRow;
import com.muyu.cineguide.service.TraceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/diet/debug")
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/traces/{traceId}")
    public RequestTraceRow findByTraceId(@RequestHeader(value = DietConstants.USER_ID,defaultValue = "1") Long userId, @PathVariable String traceId){
        return traceService.findByTraceId(userId,traceId);
    }

    @GetMapping("/sessions/{sessionId}/traces")
    public List<RequestTraceRow> findBySessionId(@RequestHeader(value = DietConstants.USER_ID,defaultValue = "1") Long userId, @PathVariable String sessionId, @RequestParam(value = "limit", required = false) Integer limit){

        return traceService.findBySessionId(userId,sessionId,limit);
    }

    @GetMapping("/traces")
    public List<RequestTraceRow> findByTime(
            @RequestHeader(value = DietConstants.USER_ID, defaultValue = "1") Long userId,
            @RequestParam("startAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime startAt,
            @RequestParam("endAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime endAt,
            @RequestParam(value = "onlyUnlabeled", required = false) Boolean onlyUnlabeled,
            @RequestParam(value = "limit", required = false) Integer limit
            ){
        return traceService.findByTimeRange(
                userId,
                startAt,
                endAt,
                onlyUnlabeled,
                limit);
    }
}
