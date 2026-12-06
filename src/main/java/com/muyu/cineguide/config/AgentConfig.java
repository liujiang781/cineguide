package com.muyu.cineguide.config;

import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean("intentModel")
    public Model intentModel(
            @Value("${agentscope.dashscope.api-key}") String apiKey,
            @Value("${diet.llm.light-model}") String modelName) {
        return DashScopeChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }
}