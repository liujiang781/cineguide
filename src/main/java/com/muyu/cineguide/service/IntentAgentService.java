package com.muyu.cineguide.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.muyu.cineguide.enums.INTENT;
import com.muyu.cineguide.exception.DietException;
import com.muyu.cineguide.model.IntentResult;
import com.muyu.cineguide.model.SlotBundle;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.Agent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.model.Model;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class IntentAgentService {

    private final Model model;
    private final ObjectMapper objectMapper;
    private final SlotOptionService slotOptionService;

    public IntentAgentService(@Qualifier("intentModel") Model model, ObjectMapper objectMapper, SlotOptionService slotOptionService) {
        this.model = model;
        this.objectMapper = objectMapper;
        this.slotOptionService = slotOptionService;
    }


    public IntentResult recognise(String message) {
        if (message == null || message.isBlank()) {
            throw new DietException("用户消息为空");
        }

        try {
            String PROMPT = """
                    你负责识别用户的饮食意图，并提取当前消息的槽位。
                    你只输出一个JSON对象，不要输出解释或者Markdown代码块。
                    
                    intent必须从以下枚举中选择：
                    %s
                    
                    slots包含以下七个字段，值均为字符串数组：
                    mealTime、mood、scene、healthGoal、
                    cuisine、taste、convenience。
                    
                    槽位值只能从以下对应字典中选择：
                    %s
                    
                    未提及的槽位返回空数组，不要自行补充。
                    输出结构：{"intent":"枚举值","slots":{...}}
                    """.formatted(
                    Arrays.toString(INTENT.values()),
                    objectMapper.writeValueAsString(
                            slotOptionService.findAllOptions())

            );

            //每次创建独立的agent，避免请求之间共享对话记忆
            ReActAgent agent = ReActAgent.builder()
                    .name("intent_name")
                    .model(model)
                    .sysPrompt(PROMPT)
                    .memory(new InMemoryMemory())
                    .build();

            Msg response = agent.call(
                    Msg.builder()
                            .role(MsgRole.USER)
                            .textContent(message)
                            .build()
            ).block(Duration.ofSeconds(60));


            if (response == null || response.getTextContent() == null){
                throw new DietException("意图识别返回为空");
            }

            //把ai返回的Json对象转化成java可以使用的意图枚举
            JsonNode root = objectMapper.readTree(response.getTextContent());
            INTENT intent = INTENT.valueOf(root.path("intent").asText());

            JsonNode node = root.path("slots");

            if (!node.isObject()){
                throw new DietException("意图识别缺少slots对象");
            }

            SlotBundle slots = new SlotBundle(
                    readValues(node, "mealTime"),
                    readValues(node, "mood"),
                    readValues(node, "scene"),
                    readValues(node, "healthGoal"),
                    readValues(node, "cuisine"),
                    readValues(node, "taste"),
                    readValues(node, "convenience")
            );

            slotOptionService.validate(slots);

            IntentResult result = new IntentResult();
            result.setIntent(intent);
            result.setSlots(slots);
            return result;
        }catch (DietException e){
            throw e;
        }catch (Exception e){
            throw new DietException("意图识别失败", e);
        }

    }

    private List<String> readValues(JsonNode slots, String field) {
        JsonNode values = slots.path(field);

        // 未提及的槽位，按空列表处理。
        if (values.isMissingNode() || values.isNull()) {
            return List.of();
        }

        if (!values.isArray()){
            throw new DietException("槽位字段必须为数组：" + field);
        }

        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            if (!value.isTextual()) {
                throw new DietException("槽位标签必须为字符串：" + field);
            }
            result.add(value.asText());
        }
        return result;
    }
}
