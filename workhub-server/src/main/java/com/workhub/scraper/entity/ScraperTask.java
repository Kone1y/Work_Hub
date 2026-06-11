package com.workhub.scraper.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("scraper_task")
public class ScraperTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String url;
    private String extractMode;
    private String extractRule;
    private String status;
    private Integer resultCount;
    private String errorMessage;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
