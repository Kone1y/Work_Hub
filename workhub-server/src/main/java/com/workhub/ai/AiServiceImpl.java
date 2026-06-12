package com.workhub.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "workhub.ai", name = "enabled", havingValue = "true")
public class AiServiceImpl implements AiService {

    @Value("${workhub.ai.api-base-url}")
    private String apiBaseUrl;

    @Value("${workhub.ai.api-key}")
    private String apiKey;

    @Value("${workhub.ai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String summarize(String text, int maxLength) {
        String prompt = "请将以下内容总结为不超过" + maxLength + "字的摘要，直接输出摘要内容，不要加前缀：\n\n" + text;
        return callChatApi(prompt);
    }

    @Override
    public List<String> suggestTags(String title, String content) {
        String prompt = "根据以下标题和内容，推荐3-5个适合的分类标签，用JSON数组格式返回，只返回标签列表，不要其他内容：\n标题：" + title + "\n内容：" + (content != null ? content.substring(0, Math.min(content.length(), 500)) : "");
        String result = callChatApi(prompt);
        return parseStringList(result);
    }

    @SuppressWarnings("unchecked")
    private String callChatApi(String prompt) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            List<Map<String, Object>> messages = List.of(message);
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("max_tokens", 1024);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(
                    apiBaseUrl + "/chat/completions", entity, Map.class);

            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
                    return (String) msg.get("content");
                }
            }
        } catch (Exception e) {
            log.error("AI API call failed", e);
        }
        return "";
    }

    private List<String> parseStringList(String json) {
        try {
            if (json == null || json.isBlank()) return new ArrayList<>();
            json = json.trim();
            if (json.startsWith("[")) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                return mapper.readValue(json, List.class);
            }
            return List.of(json.split("[,，]"));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
