package com.workhub.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.note.entity.NoteTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface NoteTagMapper extends BaseMapper<NoteTag> {
    @Select("SELECT DISTINCT name FROM note_tag ORDER BY name")
    List<String> findAllTagNames();
}
