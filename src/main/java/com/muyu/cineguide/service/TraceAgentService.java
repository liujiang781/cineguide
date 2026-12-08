package com.muyu.cineguide.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muyu.cineguide.enums.TraceStatus;
import com.muyu.cineguide.mapper.AgentTraceMapper;
import com.muyu.cineguide.model.RequestTraceRow;
import com.muyu.cineguide.model.TraceContext;
import com.muyu.cineguide.model.TraceEvent;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.model.Model;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class TraceAgentService {

    private final ObjectMapper objectMapper;
    private final AgentTraceMapper agentTraceMapper;

    public TraceAgentService(ObjectMapper objectMapper, AgentTraceMapper agentTraceMapper) {
        this.objectMapper = objectMapper;
        this.agentTraceMapper = agentTraceMapper;
    }

    public TraceContext start(String sessionId, Long userId){
        TraceContext traceContext = new TraceContext();
        traceContext.setTraceId("trace_" + UUID.randomUUID());
        traceContext.setSessionId(sessionId);
        traceContext.setUserId(userId);
        traceContext.setStartAtNanos(System.nanoTime());
        traceContext.setEvents(new ArrayList<>());
        traceContext.setStatus(TraceStatus.RUNNING);

        return traceContext;
    }


    public void record(TraceContext context, String eventType, String phase, Object input, Object output){
        try {
            TraceEvent event = new TraceEvent(
                    context.getEvents().size()+1,
                    eventType,
                    phase,
                    objectMapper.valueToTree(input),
                    objectMapper.valueToTree(output),
                    (System.nanoTime() - context.getStartAtNanos())/1000000,
                    LocalDateTime.now()
            );

            context.getEvents().add(event);
        } catch (Exception e) {
            log.warn("Trace 事件记录失败，traceId={}，eventType={}",
                    context.getTraceId(),
                    eventType,
                    e);
        }
    }

    public void fail(TraceContext context, RuntimeException error){
        String errorMessage =
                error.getClass().getSimpleName() + ": "
                + error.getMessage();
        context.setStatus(TraceStatus.FAILED);
        context.setErrorMessage(errorMessage);

        record(context, "REQUEST_FAILED", "REQUEST", null, errorMessage);
    }

    public void finish(TraceContext context) {

        try {
            if (context.getStatus() == TraceStatus.RUNNING) {
                context.setStatus(TraceStatus.SUCCESS);
            }

            RequestTraceRow row = new RequestTraceRow();

            row.setTraceId(context.getTraceId());
            row.setSessionId(context.getSessionId());
            row.setUserId(context.getUserId());
            row.setStatus(context.getStatus().name());
            row.setEventCount(context.getEvents().size());
            row.setDurationMs((System.nanoTime() - context.getStartAtNanos()) / 1000000);
            row.setErrorMessage(context.getErrorMessage());
            row.setTraceJson(objectMapper.writeValueAsString(
                    Map.of("events", context.getEvents())
            ));

            int rows = agentTraceMapper.insert(row);

            if (rows != 1){
                log.warn("Trace 保存失败，traceId={}", context.getTraceId());            }
        } catch (Exception e) {
            log.warn("Trace 保存异常，traceId={}", context.getTraceId(), e);
        }
    }

    public Msg callAgent(
            TraceContext context,
            String agentName,
            Model model,
            ReActAgent agent,
            String input
    ) {
        long startedAt = System.nanoTime();
        Msg response = null;
        RuntimeException failure = null;

        try {
            response = agent.call(
                    Msg.builder()
                            .role(MsgRole.USER)
                            .textContent(input)
                            .build()
            ).block(Duration.ofSeconds(60));

            return response;
        } catch (RuntimeException e) {
            failure = e;
            throw e;
        } finally {
            long latencyMs =
                    (System.nanoTime() - startedAt) / 1_000_000;

            recordAgentCall(
                    context,
                    agentName,
                    model,
                    input,
                    response,
                    latencyMs,
                    failure
            );
        }
    }

    private void recordAgentCall(
            TraceContext context,
            String agentName,
            Model model,
            String input,
            Msg response,
            long latencyMs,
            RuntimeException failure
    ) {
        try {
            Long inputTokens = null;
            Long outputTokens = null;
            Long totalTokens = null;

            if (response != null && response.getChatUsage() != null) {
                var usage = response.getChatUsage();

                inputTokens = (long) usage.getInputTokens();
                outputTokens = (long) usage.getOutputTokens();
                totalTokens = (long) usage.getTotalTokens();
            }

            String errorMessage = failure == null
                    ? null
                    : failure.getClass().getSimpleName()
                    + ": " + failure.getMessage();

            TraceEvent event = new TraceEvent(
                    context.getEvents().size() + 1,
                    "AGENT_CALL",
                    "AGENT",
                    objectMapper.valueToTree(input),
                    objectMapper.valueToTree(
                            response == null
                                    ? null
                                    : response.getTextContent()
                    ),
                    (System.nanoTime() - context.getStartAtNanos())
                            / 1_000_000,
                    LocalDateTime.now(),
                    agentName,
                    model.getModelName(),
                    latencyMs,
                    inputTokens,
                    outputTokens,
                    totalTokens,
                    errorMessage
            );

            context.getEvents().add(event);
        } catch (Exception e) {
            log.warn(
                    "Agent 调用记录失败，traceId={}，agentName={}",
                    context.getTraceId(),
                    agentName,
                    e
            );
        }
    }

    public void recordFallback(
            TraceContext context,
            String agentName,
            String reason,
            String strategy,
            Exception error,
            Object fallbackResult
    ) {
        record(
                context,
                "AGENT_FALLBACK",
                "AGENT",
                Map.of(
                        "agentName", agentName,
                        "reason", reason,
                        "strategy", strategy,
                        "errorMessage", error == null
                                ? ""
                                : error.getClass().getSimpleName()
                                + ": " + error.getMessage()
                ),
                fallbackResult
        );
    }


}
