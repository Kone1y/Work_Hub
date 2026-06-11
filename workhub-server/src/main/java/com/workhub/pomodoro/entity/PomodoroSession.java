package com.workhub.pomodoro.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pomodoro_session")
public class PomodoroSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long todoId;
    private Integer duration;
    private String type;
    private Boolean completed;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}
