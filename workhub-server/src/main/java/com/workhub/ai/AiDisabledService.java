package com.workhub.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@ConditionalOnProperty(prefix = "workhub.ai", name = "enabled", havingValue = "false", matchIfMissing = true)
public class AiDisabledService implements AiService {

    @Override
    public String summarize(String text, int maxLength) {
        return "";
    }

    @Override
    public List<String> suggestTags(String title, String content) {
        return new ArrayList<>();
    }
}
