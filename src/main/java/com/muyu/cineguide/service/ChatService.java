package com.muyu.cineguide.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muyu.cineguide.enums.INTENT;
import com.muyu.cineguide.enums.PHASE;
import com.muyu.cineguide.enums.ROLE;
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

    public ChatService(IntentAgentService intentAgentService, SessionMapper sessionMapper, ObjectMapper objectMapper, SlotMergeService slotMergeService, ClarifyRuleService clarifyRuleService, MealService mealService, MealRankService mealRankService, RecommendResponseAgentService recommendResponseAgentService) {
        this.intentAgentService = intentAgentService;
        this.sessionMapper = sessionMapper;
        this.objectMapper = objectMapper;
        this.slotMergeService = slotMergeService;
        this.clarifyRuleService = clarifyRuleService;
        this.mealService = mealService;
        this.mealRankService = mealRankService;
        this.recommendResponseAgentService = recommendResponseAgentService;
    }


    public ChatResponse chat(Long userId, ChatRequest request) {
        SessionRow sessionRow;

        if (request.sessionId() == null || request.sessionId().isBlank()){
            String sessionId = "sess_" + UUID.randomUUID().toString().replace("-","");
            sessionRow = new SessionRow();
            sessionRow.setId(sessionId);
            sessionRow.setUserId(userId);
            sessionRow.setPhase(PHASE.START);
            sessionRow.setSlots("{}");
            sessionRow.setLastRecommendations("[]");

            int create = sessionMapper.createSession(sessionRow);
            if (create != 1){
                throw new DietException("创建会话失败");
            }
        }else{
            sessionRow = sessionMapper.findSession(request.sessionId(), userId);

        }

        if (sessionRow == null){
            throw new DietException("会话不存在/无权访问");
        }

        SessionMessageRow sessionUserMessage = new SessionMessageRow();
        sessionUserMessage.setSessionId(sessionRow.getId());
        sessionUserMessage.setRole(ROLE.user);
        sessionUserMessage.setContent(request.message());

        int createMessage = sessionMapper.createMessage(sessionUserMessage);
        if (createMessage != 1){
            throw new DietException("保存用户消息失败");
        }


        IntentResult assistantMessage = intentAgentService.recognise(request.message());

        String input = request.message().trim();
        boolean wantsAnotherBatch =
                input.equals("换一批")
                        || input.equals("再换一批")
                        || input.equals("换一批吧");

        if (wantsAnotherBatch) {
            assistantMessage.setIntent(INTENT.MEAL_ADJUST);
        }

        //读取历史槽位
        SlotBundle historySlots = readSlots(sessionRow.getSlots());
        //与本轮槽位合并
        SlotBundle mergedSlots = slotMergeService.merge(historySlots,assistantMessage.getSlots());
        //判断是否需要追问
        List<String> missingSlots = clarifyRuleService.missingSlots(mergedSlots);
        sessionRow.setPhase(missingSlots.isEmpty() ? PHASE.RECOMMEND : PHASE.CLARIFY);

        // 把槽位对象转换成数据库保存的 JSON 字符串。
        try {
            sessionRow.setSlots(objectMapper.writeValueAsString(mergedSlots));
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
            //保存助手消息
            SessionMessageRow sessionAssistantMessage = new SessionMessageRow();
            sessionUserMessage.setSessionId(sessionRow.getId());
            sessionAssistantMessage.setRole(ROLE.assistant);
            sessionAssistantMessage.setContent(question);
            sessionAssistantMessage.setIntent(assistantMessage.getIntent());

            //返回与数据库中一致的追问

            return new ChatResponse(
                    sessionRow.getId(),
                    question,
                    List.of()
            );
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
                request.sourceMode(),
                userId,
                mergedSlots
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

        List<MealResponse> meals = rankedMeals.stream().limit(3)
                .map(MealResponse::from)
                .toList();


        String speechText = recommendResponseAgentService.recommend(
                request.message(),
                mergedSlots,
                meals
                );

        SessionMessageRow assistantReply = new SessionMessageRow();
        assistantReply.setSessionId(sessionRow.getId());
        assistantReply.setRole(ROLE.assistant);
        assistantReply.setContent(speechText);
        assistantReply.setIntent(INTENT.MEAL_RECOMMENDATION);

        int inserted = sessionMapper.createMessage(assistantReply);
        if (inserted != 1){
            throw new DietException("保存助手消息失败");
        }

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
                speechText,
                meals
        );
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
}
