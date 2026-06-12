package com.workhub.bookmark.controller;

import com.workhub.ai.AiService;
import com.workhub.bookmark.entity.Bookmark;
import com.workhub.bookmark.service.BookmarkService;
import com.workhub.common.result.R;
import com.workhub.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final AiService aiService;

    @GetMapping
    public R<PageResult<Bookmark>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        return R.ok(bookmarkService.list(page, size, keyword, tag));
    }

    @PostMapping
    public R<Bookmark> create(@RequestBody CreateBookmarkRequest req) {
        return R.ok(bookmarkService.create(req.getUrl(), req.getTags()));
    }

    @GetMapping("/{id}")
    public R<Bookmark> getById(@PathVariable Long id) {
        return R.ok(bookmarkService.getById(id));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody UpdateBookmarkRequest req) {
        bookmarkService.update(id, req.getTitle(), req.getTags());
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        bookmarkService.delete(id);
        return R.ok();
    }

    @PostMapping("/{id}/star")
    public R<Void> toggleStar(@PathVariable Long id) {
        bookmarkService.toggleStar(id);
        return R.ok();
    }

    @GetMapping("/tags")
    public R<List<String>> getAllTags() {
        return R.ok(bookmarkService.getAllTags());
    }

    @PostMapping("/suggest-tags")
    public R<List<String>> suggestTags(@RequestBody SuggestTagsRequest req) {
        Bookmark bookmark = bookmarkService.getById(req.getId());
        List<String> tags = aiService.suggestTags(
                bookmark.getTitle() != null ? bookmark.getTitle() : bookmark.getUrl(),
                bookmark.getDescription()
        );
        return R.ok(tags);
    }

    @lombok.Data
    public static class SuggestTagsRequest {
        private Long id;
    }

    @lombok.Data
    public static class CreateBookmarkRequest {
        private String url;
        private List<String> tags;
    }

    @lombok.Data
    public static class UpdateBookmarkRequest {
        private String title;
        private List<String> tags;
    }
}
