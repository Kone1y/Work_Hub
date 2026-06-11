package com.workhub.bookmark.service;

import com.workhub.bookmark.entity.Bookmark;
import com.workhub.common.result.PageResult;
import java.util.List;

public interface BookmarkService {
    Bookmark create(String url, List<String> tags);
    PageResult<Bookmark> list(int page, int size, String keyword, String tag);
    Bookmark getById(Long id);
    void update(Long id, String title, List<String> tags);
    void delete(Long id);
    void toggleStar(Long id);
    List<String> getAllTags();
}
