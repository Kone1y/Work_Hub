package com.workhub.note.controller;

import com.workhub.ai.AiService;
import com.workhub.common.result.R;
import com.workhub.common.result.PageResult;
import com.workhub.note.entity.Note;
import com.workhub.note.entity.NoteFolder;
import com.workhub.note.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;
    private final AiService aiService;

    // 笔记 CRUD
    @GetMapping("/notes")
    public R<PageResult<Note>> listNotes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        return R.ok(noteService.list(page, size, folderId, keyword, tag));
    }

    @PostMapping("/notes")
    public R<Note> createNote(@RequestBody CreateNoteRequest req) {
        return R.ok(noteService.create(req.getTitle(), req.getContent(), req.getFolderId(), req.getTags()));
    }

    @GetMapping("/notes/{id}")
    public R<Note> getNote(@PathVariable Long id) {
        return R.ok(noteService.getById(id));
    }

    @PutMapping("/notes/{id}")
    public R<Void> updateNote(@PathVariable Long id, @RequestBody UpdateNoteRequest req) {
        noteService.update(id, req.getTitle(), req.getContent(), req.getFolderId(), req.getTags());
        return R.ok();
    }

    @DeleteMapping("/notes/{id}")
    public R<Void> deleteNote(@PathVariable Long id) {
        noteService.delete(id);
        return R.ok();
    }

    @GetMapping("/notes/tags")
    public R<List<String>> getAllTags() {
        return R.ok(noteService.getAllTags());
    }

    @PostMapping("/notes/{id}/summary")
    public R<String> generateSummary(@PathVariable Long id) {
        Note note = noteService.getById(id);
        String summary = aiService.summarize(note.getContent(), 200);
        return R.ok(summary);
    }

    // 文件夹 CRUD
    @GetMapping("/notes/folders")
    public R<List<NoteFolder>> listFolders() {
        return R.ok(noteService.getAllFolders());
    }

    @PostMapping("/notes/folders")
    public R<NoteFolder> createFolder(@RequestBody CreateFolderRequest req) {
        return R.ok(noteService.createFolder(req.getName(), req.getParentId()));
    }

    @PutMapping("/notes/folders/{id}")
    public R<Void> updateFolder(@PathVariable Long id, @RequestBody UpdateFolderRequest req) {
        noteService.updateFolder(id, req.getName(), req.getParentId());
        return R.ok();
    }

    @DeleteMapping("/notes/folders/{id}")
    public R<Void> deleteFolder(@PathVariable Long id) {
        noteService.deleteFolder(id);
        return R.ok();
    }

    @lombok.Data
    public static class CreateNoteRequest {
        private String title;
        private String content;
        private Long folderId;
        private List<String> tags;
    }

    @lombok.Data
    public static class UpdateNoteRequest {
        private String title;
        private String content;
        private Long folderId;
        private List<String> tags;
    }

    @lombok.Data
    public static class CreateFolderRequest {
        private String name;
        private Long parentId;
    }

    @lombok.Data
    public static class UpdateFolderRequest {
        private String name;
        private Long parentId;
    }
}
