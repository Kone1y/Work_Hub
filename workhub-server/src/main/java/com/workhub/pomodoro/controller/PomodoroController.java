package com.workhub.pomodoro.controller;

import com.workhub.common.result.R;
import com.workhub.common.result.PageResult;
import com.workhub.pomodoro.entity.PomodoroSession;
import com.workhub.pomodoro.entity.Todo;
import com.workhub.pomodoro.service.PomodoroService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroService pomodoroService;

    // Todo CRUD
    @GetMapping("/todos")
    public R<PageResult<Todo>> listTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String priority) {
        return R.ok(pomodoroService.listTodos(page, size, completed, priority));
    }

    @PostMapping("/todos")
    public R<Todo> createTodo(@RequestBody CreateTodoRequest req) {
        return R.ok(pomodoroService.createTodo(req.getTitle(), req.getDescription(), req.getPriority(), req.getDueDate()));
    }

    @PutMapping("/todos/{id}")
    public R<Void> updateTodo(@PathVariable Long id, @RequestBody UpdateTodoRequest req) {
        pomodoroService.updateTodo(id, req.getTitle(), req.getDescription(), req.getPriority(), req.getDueDate(), req.getCompleted());
        return R.ok();
    }

    @DeleteMapping("/todos/{id}")
    public R<Void> deleteTodo(@PathVariable Long id) {
        pomodoroService.deleteTodo(id);
        return R.ok();
    }

    @PostMapping("/todos/{id}/toggle")
    public R<Void> toggleTodo(@PathVariable Long id) {
        pomodoroService.toggleTodo(id);
        return R.ok();
    }

    // Pomodoro
    @PostMapping("/pomodoro/start")
    public R<PomodoroSession> startPomodoro(@RequestBody StartSessionRequest req) {
        return R.ok(pomodoroService.startSession(req.getTodoId(), req.getType()));
    }

    @PostMapping("/pomodoro/stop")
    public R<PomodoroSession> stopPomodoro(@RequestParam Long sessionId) {
        return R.ok(pomodoroService.stopSession(sessionId));
    }

    @GetMapping("/pomodoro/current")
    public R<PomodoroSession> getCurrentSession() {
        return R.ok(pomodoroService.getCurrentSession());
    }

    @GetMapping("/pomodoro/stats")
    public R<Map<String, Object>> getStats(@RequestParam(defaultValue = "day") String period) {
        return R.ok(pomodoroService.getStats(period));
    }

    @lombok.Data
    public static class CreateTodoRequest {
        private String title;
        private String description;
        private String priority;
        private LocalDate dueDate;
    }

    @lombok.Data
    public static class UpdateTodoRequest {
        private String title;
        private String description;
        private String priority;
        private LocalDate dueDate;
        private Boolean completed;
    }

    @lombok.Data
    public static class StartSessionRequest {
        private Long todoId;
        private String type;
    }
}
