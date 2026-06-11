package com.workhub.note.service;

import com.workhub.common.result.PageResult;
import com.workhub.note.entity.Note;
import com.workhub.note.entity.NoteFolder;
import java.util.List;

public interface NoteService {
    Note create(String title, String content, Long folderId, List<String> tags);
    PageResult<Note> list(int page, int size, Long folderId, String keyword, String tag);
    Note getById(Long id);
    void update(Long id, String title, String content, Long folderId, List<String> tags);
    void delete(Long id);
    List<String> getAllTags();

    // 文件夹
    NoteFolder createFolder(String name, Long parentId);
    List<NoteFolder> getAllFolders();
    void updateFolder(Long id, String name, Long parentId);
    void deleteFolder(Long id);
}
