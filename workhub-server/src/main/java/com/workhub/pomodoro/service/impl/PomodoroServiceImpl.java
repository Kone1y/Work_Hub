package com.workhub.pomodoro.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workhub.common.exception.BusinessException;
import com.workhub.common.result.PageResult;
import com.workhub.pomodoro.entity.PomodoroSession;
import com.workhub.pomodoro.entity.Todo;
import com.workhub.pomodoro.mapper.PomodoroSessionMapper;
import com.workhub.pomodoro.mapper.TodoMapper;
import com.workhub.pomodoro.service.PomodoroService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PomodoroServiceImpl implements PomodoroService {

    private final TodoMapper todoMapper;
    private final PomodoroSessionMapper sessionMapper;
    private final StringRedisTemplate redisTemplate;

    private static final String CURRENT_SESSION_KEY = "pomodoro:current_session";

    @Override
    public Todo createTodo(String title, String description, String priority, LocalDate dueDate) {
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setDescription(description);
        todo.setPriority(priority != null ? priority : "medium");
        todo.setDueDate(dueDate);
        todo.setCompleted(false);
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.insert(todo);
        return todo;
    }

    @Override
    public PageResult<Todo> listTodos(int page, int size, Boolean completed, String priority) {
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<>();
        if (completed != null) wrapper.eq(Todo::getCompleted, completed);
        if (priority != null && !priority.isBlank()) wrapper.eq(Todo::getPriority, priority);
        wrapper.orderByDesc(Todo::getCreatedAt);

        Page<Todo> result = todoMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    @Override
    public void updateTodo(Long id, String title, String description, String priority, LocalDate dueDate, Boolean completed) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null) throw new BusinessException("待办不存在");
        if (title != null) todo.setTitle(title);
        if (description != null) todo.setDescription(description);
        if (priority != null) todo.setPriority(priority);
        if (dueDate != null) todo.setDueDate(dueDate);
        if (completed != null) {
            todo.setCompleted(completed);
            todo.setCompletedAt(completed ? LocalDateTime.now() : null);
        }
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.updateById(todo);
    }

    @Override
    public void deleteTodo(Long id) {
        todoMapper.deleteById(id);
    }

    @Override
    public void toggleTodo(Long id) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null) throw new BusinessException("待办不存在");
        todo.setCompleted(!todo.getCompleted());
        todo.setCompletedAt(todo.getCompleted() ? LocalDateTime.now() : null);
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.updateById(todo);
    }

    @Override
    public PomodoroSession startSession(Long todoId, String type) {
        // 检查是否有进行中的session
        PomodoroSession current = getCurrentSession();
        if (current != null) {
            throw new BusinessException("已有进行中的番茄钟，请先结束");
        }

        PomodoroSession session = new PomodoroSession();
        session.setTodoId(todoId);
        session.setType(type != null ? type : "work");
        session.setDuration(0);
        session.setCompleted(false);
        session.setStartedAt(LocalDateTime.now());
        sessionMapper.insert(session);

        redisTemplate.opsForValue().set(CURRENT_SESSION_KEY, session.getId().toString());

        return session;
    }

    @Override
    public PomodoroSession stopSession(Long sessionId) {
        PomodoroSession session = sessionMapper.selectById(sessionId);
        if (session == null) throw new BusinessException("番茄钟记录不存在");
        session.setEndedAt(LocalDateTime.now());
        session.setDuration((int) java.time.Duration.between(session.getStartedAt(), session.getEndedAt()).getSeconds());
        session.setCompleted(true);
        sessionMapper.updateById(session);

        redisTemplate.delete(CURRENT_SESSION_KEY);

        return session;
    }

    @Override
    public PomodoroSession getCurrentSession() {
        String sessionId = redisTemplate.opsForValue().get(CURRENT_SESSION_KEY);
        if (sessionId == null) return null;
        return sessionMapper.selectById(Long.parseLong(sessionId));
    }

    @Override
    public Map<String, Object> getStats(String period) {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime start;

        switch (period != null ? period : "day") {
            case "week" -> start = LocalDateTime.now().minusWeeks(1);
            case "month" -> start = LocalDateTime.now().minusMonths(1);
            default -> start = LocalDate.now().atStartOfDay();
        }

        // 专注时间（秒）
        Long focusSeconds = sessionMapper.selectList(
                new LambdaQueryWrapper<PomodoroSession>()
                        .eq(PomodoroSession::getType, "work")
                        .eq(PomodoroSession::getCompleted, true)
                        .ge(PomodoroSession::getStartedAt, start))
                .stream()
                .mapToLong(s -> s.getDuration() != null ? s.getDuration() : 0)
                .sum();

        // 完成番茄数
        Long completedSessions = sessionMapper.selectCount(
                new LambdaQueryWrapper<PomodoroSession>()
                        .eq(PomodoroSession::getType, "work")
                        .eq(PomodoroSession::getCompleted, true)
                        .ge(PomodoroSession::getStartedAt, start));

        // 完成待办数
        Long completedTodos = todoMapper.selectCount(
                new LambdaQueryWrapper<Todo>()
                        .eq(Todo::getCompleted, true)
                        .ge(Todo::getCompletedAt, start));

        stats.put("focusSeconds", focusSeconds);
        stats.put("focusMinutes", focusSeconds / 60);
        stats.put("completedSessions", completedSessions);
        stats.put("completedTodos", completedTodos);

        return stats;
    }
}
