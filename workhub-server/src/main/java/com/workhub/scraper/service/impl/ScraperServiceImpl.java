package com.workhub.scraper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workhub.common.exception.BusinessException;
import com.workhub.common.result.PageResult;
import com.workhub.scraper.entity.ScraperResult;
import com.workhub.scraper.entity.ScraperTask;
import com.workhub.scraper.mapper.ScraperResultMapper;
import com.workhub.scraper.mapper.ScraperTaskMapper;
import com.workhub.scraper.service.ScraperService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScraperServiceImpl implements ScraperService {

    private final ScraperTaskMapper taskMapper;
    private final ScraperResultMapper resultMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${workhub.scraper.service-url:http://localhost:8001}")
    private String scraperServiceUrl;

    @Override
    @Transactional
    public ScraperTask createTask(String url, String extractMode, String extractRule) {
        ScraperTask task = new ScraperTask();
        task.setUrl(url);
        task.setExtractMode(extractMode);
        task.setExtractRule(extractRule);
        task.setStatus("pending");
        task.setResultCount(0);
        task.setCreatedAt(LocalDateTime.now());
        taskMapper.insert(task);

        try {
            task.setStatus("running");
            taskMapper.updateById(task);

            // 调用 Python 爬虫服务
            String apiUrl = scraperServiceUrl + "/scraper/fetch";
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("url", url);
            requestBody.put("mode", extractMode);
            requestBody.put("rule", extractRule != null ? extractRule : "");

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(apiUrl, requestBody, Map.class);

            if (response != null && response.containsKey("data")) {
                Object data = response.get("data");
                saveResults(task.getId(), data);
                task.setResultCount(resultMapper.selectCount(
                        new LambdaQueryWrapper<ScraperResult>().eq(ScraperResult::getTaskId, task.getId())).intValue());
            }

            task.setStatus("completed");
        } catch (Exception e) {
            log.error("Scraper task failed", e);
            task.setStatus("failed");
            task.setErrorMessage(e.getMessage());
        }

        task.setCompletedAt(LocalDateTime.now());
        taskMapper.updateById(task);
        return task;
    }

    @SuppressWarnings("unchecked")
    private void saveResults(Long taskId, Object data) {
        if (data instanceof Map) {
            // fulltext 模式: {"text": "..."}
            Map<String, Object> map = (Map<String, Object>) data;
            if (map.containsKey("text")) {
                ScraperResult result = new ScraperResult();
                result.setTaskId(taskId);
                result.setRowIndex(0);
                result.setData(map);
                resultMapper.insert(result);
            }
        } else if (data instanceof List) {
            // css/table 模式: [{...}, {...}]
            List<Map<String, Object>> items = (List<Map<String, Object>>) data;
            for (int i = 0; i < items.size(); i++) {
                ScraperResult result = new ScraperResult();
                result.setTaskId(taskId);
                result.setRowIndex(i);
                result.setData(items.get(i));
                resultMapper.insert(result);
            }
        }
    }

    @Override
    public PageResult<ScraperTask> listTasks(int page, int size) {
        Page<ScraperTask> result = taskMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ScraperTask>().orderByDesc(ScraperTask::getCreatedAt));
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    @Override
    public ScraperTask getTask(Long id) {
        ScraperTask task = taskMapper.selectById(id);
        if (task == null) throw new BusinessException("爬取任务不存在");
        return task;
    }

    @Override
    public List<ScraperResult> getResults(Long taskId) {
        return resultMapper.selectList(
                new LambdaQueryWrapper<ScraperResult>()
                        .eq(ScraperResult::getTaskId, taskId)
                        .orderByAsc(ScraperResult::getRowIndex));
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        getTask(id);
        taskMapper.deleteById(id);
        resultMapper.delete(new LambdaQueryWrapper<ScraperResult>()
                .eq(ScraperResult::getTaskId, id));
    }
}
