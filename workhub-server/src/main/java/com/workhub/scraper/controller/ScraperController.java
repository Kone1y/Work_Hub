package com.workhub.scraper.controller;

import com.workhub.common.result.R;
import com.workhub.common.result.PageResult;
import com.workhub.scraper.entity.ScraperResult;
import com.workhub.scraper.entity.ScraperTask;
import com.workhub.scraper.service.ScraperService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/scraper")
@RequiredArgsConstructor
public class ScraperController {

    private final ScraperService scraperService;

    @PostMapping("/tasks")
    public R<ScraperTask> createTask(@RequestBody CreateTaskRequest req) {
        return R.ok(scraperService.createTask(req.getUrl(), req.getMode(), req.getRule()));
    }

    @GetMapping("/tasks")
    public R<PageResult<ScraperTask>> listTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return R.ok(scraperService.listTasks(page, size));
    }

    @GetMapping("/tasks/{id}")
    public R<TaskDetail> getTask(@PathVariable Long id) {
        ScraperTask task = scraperService.getTask(id);
        List<ScraperResult> results = scraperService.getResults(id);
        return R.ok(new TaskDetail(task, results));
    }

    @DeleteMapping("/tasks/{id}")
    public R<Void> deleteTask(@PathVariable Long id) {
        scraperService.deleteTask(id);
        return R.ok();
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class TaskDetail {
        private ScraperTask task;
        private List<ScraperResult> results;
    }

    @lombok.Data
    public static class CreateTaskRequest {
        private String url;
        private String mode;
        private String rule;
    }
}
