package com.workhub.dashboard.controller;

import com.workhub.bookmark.mapper.BookmarkMapper;
import com.workhub.common.result.R;
import com.workhub.note.mapper.NoteMapper;
import com.workhub.pomodoro.entity.Todo;
import com.workhub.pomodoro.mapper.PomodoroSessionMapper;
import com.workhub.pomodoro.mapper.TodoMapper;
import com.workhub.scraper.mapper.ScraperTaskMapper;
import com.workhub.scraper.entity.ScraperTask;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final BookmarkMapper bookmarkMapper;
    private final NoteMapper noteMapper;
    private final TodoMapper todoMapper;
    private final PomodoroSessionMapper sessionMapper;
    private final ScraperTaskMapper scraperTaskMapper;

    @GetMapping
    public R<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();

        // 最近书签
        List<com.workhub.bookmark.entity.Bookmark> recentBookmarks = bookmarkMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.workhub.bookmark.entity.Bookmark>()
                        .orderByDesc(com.workhub.bookmark.entity.Bookmark::getCreatedAt)
                        .last("LIMIT 5"));
        overview.put("recentBookmarks", recentBookmarks);
        overview.put("bookmarkCount", bookmarkMapper.selectCount(null));

        // 最近笔记
        List<com.workhub.note.entity.Note> recentNotes = noteMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.workhub.note.entity.Note>()
                        .orderByDesc(com.workhub.note.entity.Note::getUpdatedAt)
                        .last("LIMIT 5"));
        overview.put("recentNotes", recentNotes);
        overview.put("noteCount", noteMapper.selectCount(null));

        // 今日待办
        LocalDate today = LocalDate.now();
        Long todoTotal = todoMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Todo>()
                        .eq(Todo::getCompleted, false));
        Long todoCompleted = todoMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Todo>()
                        .eq(Todo::getCompleted, true)
                        .ge(Todo::getCompletedAt, today.atStartOfDay()));
        overview.put("todoPending", todoTotal);
        overview.put("todoCompletedToday", todoCompleted);

        // 今日专注时间
        Long focusSeconds = sessionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.workhub.pomodoro.entity.PomodoroSession>()
                        .eq(com.workhub.pomodoro.entity.PomodoroSession::getType, "work")
                        .eq(com.workhub.pomodoro.entity.PomodoroSession::getCompleted, true)
                        .ge(com.workhub.pomodoro.entity.PomodoroSession::getStartedAt, today.atStartOfDay()))
                .stream()
                .mapToLong(s -> s.getDuration() != null ? s.getDuration() : 0)
                .sum();
        overview.put("focusMinutesToday", focusSeconds / 60);

        // 最近爬虫任务
        List<ScraperTask> recentScraperTasks = scraperTaskMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ScraperTask>()
                        .orderByDesc(ScraperTask::getCreatedAt)
                        .last("LIMIT 5"));
        overview.put("recentScraperTasks", recentScraperTasks);

        return R.ok(overview);
    }
}
