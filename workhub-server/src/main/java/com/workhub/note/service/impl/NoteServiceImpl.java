package com.workhub.note.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workhub.common.exception.BusinessException;
import com.workhub.common.result.PageResult;
import com.workhub.note.entity.Note;
import com.workhub.note.entity.NoteFolder;
import com.workhub.note.entity.NoteTag;
import com.workhub.note.mapper.NoteFolderMapper;
import com.workhub.note.mapper.NoteMapper;
import com.workhub.note.mapper.NoteTagMapper;
import com.workhub.note.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;
    private final NoteFolderMapper noteFolderMapper;
    private final NoteTagMapper noteTagMapper;

    @Override
    @Transactional
    public Note create(String title, String content, Long folderId, List<String> tags) {
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setFolderId(folderId);
        note.setWordCount(content != null ? content.length() : 0);
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());
        noteMapper.insert(note);

        saveTags(note.getId(), tags);
        return note;
    }

    @Override
    public PageResult<Note> list(int page, int size, Long folderId, String keyword, String tag) {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        if (folderId != null) {
            wrapper.eq(Note::getFolderId, folderId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Note::getTitle, keyword)
                    .or().like(Note::getContent, keyword));
        }
        if (tag != null && !tag.isBlank()) {
            wrapper.inSql(Note::getId,
                    "SELECT note_id FROM note_tag WHERE name = '" + tag + "'");
        }
        wrapper.orderByDesc(Note::getUpdatedAt);

        Page<Note> result = noteMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    @Override
    public Note getById(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) throw new BusinessException("笔记不存在");
        return note;
    }

    @Override
    @Transactional
    public void update(Long id, String title, String content, Long folderId, List<String> tags) {
        Note note = getById(id);
        if (title != null) note.setTitle(title);
        if (content != null) {
            note.setContent(content);
            note.setWordCount(content.length());
        }
        if (folderId != null) note.setFolderId(folderId);
        note.setUpdatedAt(LocalDateTime.now());
        noteMapper.updateById(note);

        if (tags != null) {
            noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>()
                    .eq(NoteTag::getNoteId, id));
            saveTags(id, tags);
        }
    }

    @Override
    public void delete(Long id) {
        getById(id);
        noteMapper.deleteById(id);
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>()
                .eq(NoteTag::getNoteId, id));
    }

    @Override
    public List<String> getAllTags() {
        return noteTagMapper.findAllTagNames();
    }

    @Override
    public NoteFolder createFolder(String name, Long parentId) {
        NoteFolder folder = new NoteFolder();
        folder.setName(name);
        folder.setParentId(parentId);
        folder.setSortOrder(0);
        noteFolderMapper.insert(folder);
        return folder;
    }

    @Override
    public List<NoteFolder> getAllFolders() {
        return noteFolderMapper.selectList(
                new LambdaQueryWrapper<NoteFolder>().orderByAsc(NoteFolder::getSortOrder));
    }

    @Override
    public void updateFolder(Long id, String name, Long parentId) {
        NoteFolder folder = noteFolderMapper.selectById(id);
        if (folder == null) throw new BusinessException("文件夹不存在");
        if (name != null) folder.setName(name);
        if (parentId != null) folder.setParentId(parentId);
        noteFolderMapper.updateById(folder);
    }

    @Override
    public void deleteFolder(Long id) {
        noteFolderMapper.deleteById(id);
        // 将该文件夹下的笔记设为无文件夹
        noteMapper.selectList(new LambdaQueryWrapper<Note>().eq(Note::getFolderId, id))
                .forEach(note -> {
                    note.setFolderId(null);
                    noteMapper.updateById(note);
                });
    }

    private void saveTags(Long noteId, List<String> tags) {
        if (tags == null) return;
        for (String tagName : tags) {
            NoteTag tag = new NoteTag();
            tag.setNoteId(noteId);
            tag.setName(tagName.trim());
            noteTagMapper.insert(tag);
        }
    }
}
