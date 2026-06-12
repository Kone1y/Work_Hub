package com.workhub.ai;

public interface AiService {
    String summarize(String text, int maxLength);

    java.util.List<String> suggestTags(String title, String content);
}
