package com.muyu.cineguide.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.muyu.cineguide.enums.INTENT;
import com.muyu.cineguide.enums.PHASE;
import com.muyu.cineguide.enums.ROLE;
import com.muyu.cineguide.enums.SourceMode;
import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.mapper.SessionMapper;
import com.muyu.cineguide.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatService {

    private final IntentAgentService intentAgentService;

    private final SessionMapper sessionMapper;

    private final ObjectMapper objectMapper;
    private final SlotMergeService slotMergeService;
    private final ClarifyRuleService clarifyRuleService;
    private final MealService mealService;
    private final MealRankService mealRankService;
    private final RecommendResponseAgentService recommendResponseAgentService;
    private final TraceAgentService traceAgentService;

    public ChatService(IntentAgentService intentAgentService, SessionMapper sessionMapper, ObjectMapper objectMapper, SlotMergeService slotMergeService, ClarifyRuleService clarifyRuleService, MealService mealService, MealRankService mealRankService, RecommendResponseAgentService recommendResponseAgentService, TraceAgentService traceAgentService) {
        this.intentAgentService = intentAgentService;
        this.sessionMapper = sessionMapper;
        this.objectMapper = objectMapper;
        this.slotMergeService = slotMergeService;
        this.clarifyRuleService = clarifyRuleService;
        this.mealService = mealService;
        this.mealRankService = mealRankService;
        this.recommendResponseAgentService = recommendResponseAgentService;
        this.traceAgentService = traceAgentService;
    }


    public ChatResponse chat(Long userId, ChatRequest request) {
        SessionRow sessionRow;

        if (request.message() == null || request.message().isBlank()){
            throw new DietException(400, "用户消息为空");
        }

        if (request.sourceMode() == null) {
            throw new DietException(400, "sourceMode不能为空");
        }

        if (request.sessionId() == null || request.sessionId().isBlank()){
            String sessionId = "sess_" + UUID.randomUUID().toString().replace("-","");
            sessionRow = new SessionRow();
            sessionRow.setId(sessionId);
            sessionRow.setUserId(userId);
            sessionRow.setPhase(PHASE.START);
            sessionRow.setSlots(writeSlots(
                    SlotBundle.empty(),
                    request.sourceMode()
            ));
            sessionRow.setLastRecommendations("[]");

            int create = sessionMapper.createSession(sessionRow);
            if (create != 1){
                throw new DietException("创建会话失败");
            }
        }else{
            sessionRow = sessionMapper.findSession(request.sessionId(), userId);

        }

        if (sessionRow == null){
            throw new DietException(400, "会话不存在/无权访问");
        }

        TraceContext context = traceAgentService.start(sessionRow.getId(), userId);

        try {
            traceAgentService.record(context,"REQUEST_RECEIVED", "HTTP",request,null);

            SourceMode sourceMode = readSourceMode(
                    sessionRow.getSlots(),
                    request.sourceMode()
            );

            // 读取历史槽位，供意图识别和后续槽位合并使用。
            SlotBundle historySlots = readSlots(sessionRow.getSlots());

            // 此时本轮用户消息还没保存，因此查询结果只包含之前的消息。
            List<SessionMessageRow> historyMessages = new ArrayList<>(
                    sessionMapper.findRecentMessages(
                            sessionRow.getId(),
                            userId,
                            8
                    )
            );

            // SQL 倒序取最近消息，传给模型前恢复为时间正序。
            Collections.reverse(historyMessages);

            SessionMessageRow sessionUserMessage = new SessionMessageRow();
            sessionUserMessage.setSessionId(sessionRow.getId());
            sessionUserMessage.setRole(ROLE.user);
            sessionUserMessage.setContent(request.message());
            sessionUserMessage.setAgentTraceId(context.getTraceId());


            int createMessage = sessionMapper.createMessage(sessionUserMessage);
            if (createMessage != 1){
                throw new DietException("保存用户消息失败");
            }

            traceAgentService.record(context,"USER_MESSAGE_RECORDED","SESSION",request,sessionUserMessage);


            //意图识别
            IntentResult assistantMessage = intentAgentService.recognise(
                    request.message(),
                    historyMessages,
                    historySlots,
                    context
            );

            traceAgentService.record(context,"INTENT_RECOGNIZED","INTENT",request.message(),assistantMessage);


            switch (assistantMessage.getIntent()){
                case OTHER -> {
                    //获取固定回复
                    String reply = "我可以帮你推荐餐食，你这顿想吃什么？";
                    insertMessage(sessionRow,assistantMessage,reply, context.getTraceId());

                    ChatResponse response = new ChatResponse(
                            sessionRow.getId(),
                            reply,
                            List.of()
                    );
                    response.traceId(context.getTraceId());

                    traceAgentService.record(
                            context,
                            "RESPONSE_READY",
                            "RESPONSE",
                            null,
                            response
                    );

                    return  response;

                }
                case HEALTH_RISK -> {
                    //健康风险处理
                    String reply = "涉及疾病、孕期或特殊身体情况的饮食需求，建议咨询医生或营养师。我可以提供一般餐食选择参考，但不能提供诊断、治疗方案或极端节食计划。";

                    insertMessage(sessionRow,assistantMessage,reply, context.getTraceId());

                    ChatResponse response = new ChatResponse(
                            sessionRow.getId(),
                            reply,
                            List.of()
                    );
                    response.traceId(context.getTraceId());

                    traceAgentService.record(
                            context,
                            "RESPONSE_READY",
                            "RESPONSE",
                            null,
                            response
                    );
                    return response;

                }
                case MEAL_PLAN -> {
                    //多餐规划处理
                    String reply = "目前暂不支持完整的多餐规划，可以先帮你选一顿。你想先安排早餐、午餐还是晚餐？";

                    insertMessage(sessionRow,assistantMessage,reply, context.getTraceId());

                    ChatResponse response = new ChatResponse(
                            sessionRow.getId(),
                            reply,
                            List.of()
                    );
                    response.traceId(context.getTraceId());

                    traceAgentService.record(
                            context,
                            "RESPONSE_READY",
                            "RESPONSE",
                            null,
                            response
                    );
                    return response;
                }
                case MEAL_RECOMMENDATION,MEAL_ADJUST,CLARIFY_NEEDED ->{
                    //与本轮槽位合并
                    SlotBundle mergedSlots = slotMergeService.merge(historySlots,assistantMessage.getSlots());

                    traceAgentService.record(context,"SLOTS_MERGED","SLOT",request.message(),mergedSlots);

                    //判断是否需要追问
                    List<String> missingSlots = clarifyRuleService.missingSlots(mergedSlots);

                    traceAgentService.record(
                            context,
                            "CLARIFY_DECISION",
                            "CLARIFY",
                            mergedSlots,
                            Map.of(
                                    "action", missingSlots.isEmpty() ? "READY" : "ASK",
                                    "missingSlots", missingSlots
                            )
                    );

                    sessionRow.setPhase(missingSlots.isEmpty() ? PHASE.RECOMMEND : PHASE.CLARIFY);

                    // 把槽位对象转换成数据库保存的 JSON 字符串。
                    try {
                        sessionRow.setSlots(writeSlots(mergedSlots,sourceMode));
                    } catch (Exception e) {
                        throw new DietException("会话槽位序列化失败", e);
                    }

                    int updated = sessionMapper.updateSessionSlots(sessionRow);
                    if (updated != 1){
                        throw new DietException("保存会话槽位失败");
                    }

                    if (!missingSlots.isEmpty()){

                        //根据缺失字段生成追问
                        String question = clarifyRuleService.fallbackQuestion(missingSlots);

                        ChatResponse response = new ChatResponse(
                                sessionRow.getId(),
                                question,
                                List.of()
                        );
                        response.traceId(context.getTraceId());

                        traceAgentService.record(
                                context,
                                "RESPONSE_READY",
                                "RESPONSE",
                                null,
                                response
                        );

                        //保存助手消息
                        insertMessage(sessionRow, assistantMessage, question, context.getTraceId());
                        //返回与数据库中一致的追问

                        return response;
                    }

                    //餐食检索
                        /*
                        明确检索规则：
                           - PUBLIC：只查公共餐食。
                           - PERSONAL：只查当前用户的个人餐食。
                           - 某个槽位为空：不限制该维度。
                           - 某个槽位非空：餐食标签与它至少有一个交集。
                           - 不同维度之间使用 AND。
                         */
                    List<MealItem> candidates = mealService.search(
                            sourceMode,
                            userId,
                            mergedSlots
                    );

                    traceAgentService.record(
                            context,
                            "MEAL_SEARCHED",
                            "SEARCH",
                            Map.of(
                                    "sourceMode", sourceMode,
                                    "slots", mergedSlots
                            ),
                            Map.of(
                                    "candidateCount", candidates.size(),
                                    "candidates", candidates
                            )
                    );

                    if (assistantMessage.getIntent() == INTENT.MEAL_ADJUST){
                        Set<Long> excludedIds;

                        try{
                            String historyJson = sessionRow.getLastRecommendations();
                            List<Long> historyIds =
                                    historyJson == null || historyJson.isBlank()
                                            ? List.of()
                                            : objectMapper.readValue(
                                            historyJson,
                                            new TypeReference<>() {
                                            }
                                    );

                            excludedIds = new HashSet<>(historyIds);
                        } catch (Exception e) {
                            throw new DietException("读取推荐历史失败", e);
                        }

                        candidates = candidates.stream()
                                .filter(item -> !excludedIds.contains(item.id()))
                                .toList();
                    }


                    List<MealItem> rankedMeals = mealRankService.rank(candidates, mergedSlots);

                    traceAgentService.record(
                            context,
                            "MEAL_RANKED",
                            "RANK",
                            candidates,
                            Map.of(
                                    "rankedCount", rankedMeals.size(),
                                    "rankedMeals", rankedMeals
                            )
                    );

                    List<MealResponse> meals = rankedMeals.stream().limit(3)
                            .map(MealResponse::from)
                            .toList();


                    String speechText = recommendResponseAgentService.recommend(
                            request.message(),
                            mergedSlots,
                            meals,
                            context
                    );

                    Long messageId = insertMessage(sessionRow, assistantMessage, speechText, context.getTraceId());

                    //合并历史推荐id
                    try{
                        //读取之前推荐过的id
                        String historyJson = sessionRow.getLastRecommendations();

                        List<Long> historyIds = historyJson == null || historyJson.isBlank()
                                ? List.of()
                                : objectMapper.readValue(
                                historyJson,
                                new TypeReference<>() {
                                }
                        );
                        //合并本轮实际返回的餐食id，去重并保留顺序
                        Set<Long> recommendedIds = new LinkedHashSet<>(historyIds);

                        for (MealResponse meal: meals){
                            recommendedIds.add(meal.id());
                        }

                        //保存累计推荐历史

                        String recommendationsJson = objectMapper.writeValueAsString(recommendedIds);
                        int updatedRecommendations = sessionMapper.updateRecommend(
                                sessionRow.getId(),
                                userId,
                                recommendationsJson
                        );

                        if (updatedRecommendations != 1){
                            throw new DietException("保留推荐历史失败");
                        }
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }

                    return new ChatResponse(
                            sessionRow.getId(),
                            messageId,
                            context.getTraceId(),
                            speechText,
                            meals
                    );
                }
            }

            throw new DietException("意图识别不准确，无法处理");
        } catch (RuntimeException e) {
            traceAgentService.fail(context,e);
            throw e;
        } finally {
            traceAgentService.finish(context);
        }
    }

    private String writeSlots(SlotBundle slots, SourceMode sourceMode) {
        ObjectNode root = objectMapper.valueToTree(slots);

        root.putObject("_meta")
                .put("sourceMode", sourceMode.name());

        try {
            return objectMapper.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new DietException("会话槽位序列化失败", e);
        }
    }

    private Long insertMessage(SessionRow sessionRow, IntentResult assistantMessage, String question,String traceId) {
        SessionMessageRow sessionAssistantMessage = new SessionMessageRow();
        sessionAssistantMessage.setSessionId(sessionRow.getId());
        sessionAssistantMessage.setRole(ROLE.assistant);
        sessionAssistantMessage.setContent(question);
        sessionAssistantMessage.setAgentTraceId(traceId);
        sessionAssistantMessage.setIntent(assistantMessage.getIntent());

        int updatedAssistantMessage = sessionMapper.createMessage(sessionAssistantMessage);
        if (updatedAssistantMessage != 1){
            throw new DietException("保存助手消息失败");
        }

        return sessionAssistantMessage.getId();
    }

    /*
    将数据库中的槽位json对象转化为slotBundle
     */
    private SlotBundle readSlots(String json) {
        if (json == null || json.isBlank()) {
            return SlotBundle.empty();
        }

        try {
            JsonNode root = objectMapper.readTree(json);

            if (root == null || !root.isObject()) {
                throw new DietException("会话槽位必须是 JSON 对象");
            }

            return new SlotBundle(
                    readSlotValues(root, "mealTime"),
                    readSlotValues(root, "mood"),
                    readSlotValues(root, "scene"),
                    readSlotValues(root, "healthGoal"),
                    readSlotValues(root, "cuisine"),
                    readSlotValues(root, "taste"),
                    readSlotValues(root, "convenience")
            );
        } catch (DietException e) {
            throw e;
        } catch (Exception e) {
            throw new DietException("历史槽位解析失败", e);
        }
    }

    private List<String> readSlotValues(JsonNode root, String field) {
        JsonNode values = root.path(field);

        // 新会话保存的是 {}，字段不存在时返回空列表。
        if (values.isMissingNode() || values.isNull()) {
            return List.of();
        }

        if (!values.isArray()) {
            throw new DietException("历史槽位字段必须为数组：" + field);
        }

        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            if (!value.isTextual()) {
                throw new DietException("历史槽位标签必须为字符串：" + field);
            }
            result.add(value.asText());
        }
        return result;
    }

    private SourceMode readSourceMode(String slotsJson, SourceMode requestMode){
        if (slotsJson == null || slotsJson.isBlank()){
            return  requestMode;
        }

        try {
            JsonNode root = objectMapper.readTree(slotsJson);
            if (root == null || !root.isObject()){
                throw new DietException("会话槽位必须为JSON对象");
            }

            String savedMode = root.path("_meta")
                    .path("sourceMode")
                    .asText(null);

            if (savedMode == null || savedMode.isBlank()){
                return requestMode;
            }

            try {
                return SourceMode.valueOf(savedMode);
            } catch (IllegalArgumentException e) {
                return requestMode;
            }
        } catch (JsonProcessingException e) {
            throw new DietException("读取会话数据源失败", e);
        }
    }
}
