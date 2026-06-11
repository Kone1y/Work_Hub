package com.workhub.pomodoro.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.pomodoro.entity.PomodoroSession;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PomodoroSessionMapper extends BaseMapper<PomodoroSession> {
}
