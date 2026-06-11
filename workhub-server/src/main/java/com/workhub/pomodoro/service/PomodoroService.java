package com.workhub.pomodoro.service;

import com.workhub.common.result.PageResult;
import com.workhub.pomodoro.entity.PomodoroSession;
import com.workhub.pomodoro.entity.Todo;

import java.util.Map;

public interface PomodoroService {
    // Todo CRUD
    Todo createTodo(String title, String description, String priority, java.time.LocalDate dueDate);
    PageResult<Todo> listTodos(int page, int size, Boolean completed, String priority);
    void updateTodo(Long id, String title, String description, String priority, java.time.LocalDate dueDate, Boolean completed);
    void deleteTodo(Long id);
    void toggleTodo(Long id);

    // Pomodoro
    PomodoroSession startSession(Long todoId, String type);
    PomodoroSession stopSession(Long sessionId);
    PomodoroSession getCurrentSession();

    // Stats
    Map<String, Object> getStats(String period);
}
