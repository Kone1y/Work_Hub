package com.workhub.bookmark.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.bookmark.entity.BookmarkTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface BookmarkTagMapper extends BaseMapper<BookmarkTag> {
    @Select("SELECT DISTINCT name FROM bookmark_tag ORDER BY name")
    List<String> findAllTagNames();
}
