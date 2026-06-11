package com.workhub.pomodoro.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.pomodoro.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {
}
