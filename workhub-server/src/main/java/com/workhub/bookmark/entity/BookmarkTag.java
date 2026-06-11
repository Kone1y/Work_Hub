package com.workhub.bookmark.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("bookmark_tag")
public class BookmarkTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bookmarkId;
    private String name;
}
