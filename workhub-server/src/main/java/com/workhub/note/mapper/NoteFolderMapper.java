package com.workhub.note.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.note.entity.NoteFolder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NoteFolderMapper extends BaseMapper<NoteFolder> {
}
