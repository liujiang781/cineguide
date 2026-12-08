package com.muyu.cineguide.service;

import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.mapper.AgentTraceMapper;
import com.muyu.cineguide.model.RequestTraceRow;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TraceService {
    private final AgentTraceMapper agentTraceMapper;

    public TraceService(AgentTraceMapper agentTraceMapper) {
        this.agentTraceMapper = agentTraceMapper;
    }

    public RequestTraceRow findByTraceId(Long userId, String traceId) {

        if (userId == null || userId <= 0) {
            throw new DietException(400, "用户ID无效");
        }

        if (traceId == null || traceId.isBlank()) {
            throw new DietException(400, "traceId不能为空");
        }

        return agentTraceMapper.findByTraceId(userId, traceId);
    }

    public List<RequestTraceRow> findBySessionId(Long userId, String sessionId, Integer limit) {

        if (userId == null || userId <= 0) {
            throw new DietException(400, "用户ID无效");
        }

        int safeLimit = limit == null
                ? 200
                : Math.max(1,Math.min(1000,limit));

        return agentTraceMapper.findBySessionId(userId,sessionId,safeLimit);

    }

    public List<RequestTraceRow> findByTimeRange(Long userId, LocalDateTime startAt, LocalDateTime endAt, Boolean onlyUnlabeled, Integer limit) {
        if (userId == null || userId <= 0) {
            throw new DietException(400, "用户ID无效");
        }

        if (startAt == null || endAt == null) {
            throw new DietException(400, "开始时间和结束时间不能为空");
        }

        if (!startAt.isBefore(endAt)) {
            throw new DietException(400, "开始时间必须早于结束时间");
        }

        int safeLimit = limit == null
                ? 200
                : Math.max(1,Math.min(1000,limit));

        boolean safeOnlyUnlabeled = Boolean.TRUE.equals(onlyUnlabeled);

        return agentTraceMapper.findByTimeRange(
                userId,
                startAt,
                endAt,
                safeOnlyUnlabeled,
                safeLimit
        );
    }
}
