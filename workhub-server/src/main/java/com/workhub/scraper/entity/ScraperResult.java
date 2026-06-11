package com.workhub.scraper.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.util.Map;

@Data
@TableName(value = "scraper_result", autoResultMap = true)
public class ScraperResult {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Integer rowIndex;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> data;
}
