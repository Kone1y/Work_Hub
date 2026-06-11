package com.workhub.scraper.service;

import com.workhub.common.result.PageResult;
import com.workhub.scraper.entity.ScraperResult;
import com.workhub.scraper.entity.ScraperTask;

import java.util.List;

public interface ScraperService {
    ScraperTask createTask(String url, String extractMode, String extractRule);
    PageResult<ScraperTask> listTasks(int page, int size);
    ScraperTask getTask(Long id);
    List<ScraperResult> getResults(Long taskId);
    void deleteTask(Long id);
}
