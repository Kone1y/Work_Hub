package com.workhub.bookmark.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workhub.bookmark.entity.Bookmark;
import com.workhub.bookmark.entity.BookmarkTag;
import com.workhub.bookmark.mapper.BookmarkMapper;
import com.workhub.bookmark.mapper.BookmarkTagMapper;
import com.workhub.bookmark.service.BookmarkService;
import com.workhub.common.exception.BusinessException;
import com.workhub.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookmarkServiceImpl implements BookmarkService {

    private final BookmarkMapper bookmarkMapper;
    private final BookmarkTagMapper bookmarkTagMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    @Transactional
    public Bookmark create(String url, List<String> tags) {
        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(url);
        bookmark.setIsStarred(false);
        bookmark.setCreatedAt(LocalDateTime.now());
        bookmark.setUpdatedAt(LocalDateTime.now());

        fetchMetadata(bookmark);

        bookmarkMapper.insert(bookmark);

        if (tags != null) {
            for (String tagName : tags) {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(bookmark.getId());
                tag.setName(tagName.trim());
                bookmarkTagMapper.insert(tag);
            }
        }

        return bookmark;
    }

    private void fetchMetadata(Bookmark bookmark) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(bookmark.getUrl()))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String html = response.body();
                bookmark.setTitle(extractTag(html, "title"));
                bookmark.setDescription(extractMetaDescription(html));
                bookmark.setFaviconUrl(extractFavicon(html, bookmark.getUrl()));
            }
        } catch (Exception e) {
            bookmark.setTitle(bookmark.getUrl());
        }
    }

    private String extractTag(String html, String tag) {
        String open = "<" + tag;
        String close = "</" + tag + ">";
        int start = html.indexOf(open);
        if (start < 0) return null;
        start = html.indexOf(">", start);
        if (start < 0) return null;
        start++;
        int end = html.indexOf(close, start);
        if (end < 0) return null;
        return html.substring(start, end).trim();
    }

    private String extractMetaDescription(String html) {
        int idx = html.indexOf("name=\"description\"");
        if (idx < 0) idx = html.indexOf("name='description'");
        if (idx < 0) return null;
        int contentStart = html.indexOf("content=\"", idx);
        if (contentStart < 0) return null;
        contentStart += 9;
        int contentEnd = html.indexOf("\"", contentStart);
        if (contentEnd < 0) return null;
        return html.substring(contentStart, contentEnd).trim();
    }

    private String extractFavicon(String html, String pageUrl) {
        int idx = html.indexOf("rel=\"icon\"");
        if (idx < 0) idx = html.indexOf("rel='icon'");
        if (idx < 0) return null;
        int hrefStart = html.indexOf("href=\"", Math.max(0, idx - 100));
        if (hrefStart < 0) return null;
        hrefStart += 6;
        int hrefEnd = html.indexOf("\"", hrefStart);
        if (hrefEnd < 0) return null;
        String href = html.substring(hrefStart, hrefEnd);
        if (href.startsWith("//")) return "https:" + href;
        if (href.startsWith("/")) {
            try {
                URI base = new URI(pageUrl);
                return base.getScheme() + "://" + base.getHost() + href;
            } catch (Exception e) {
                return null;
            }
        }
        return href;
    }

    @Override
    public PageResult<Bookmark> list(int page, int size, String keyword, String tag) {
        LambdaQueryWrapper<Bookmark> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Bookmark::getTitle, keyword)
                   .or().like(Bookmark::getUrl, keyword);
        }
        if (tag != null && !tag.isBlank()) {
            wrapper.inSql(Bookmark::getId,
                    "SELECT bookmark_id FROM bookmark_tag WHERE name = '" + tag + "'");
        }
        wrapper.orderByDesc(Bookmark::getCreatedAt);

        Page<Bookmark> result = bookmarkMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    @Override
    public Bookmark getById(Long id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null) throw new BusinessException("书签不存在");
        return bookmark;
    }

    @Override
    @Transactional
    public void update(Long id, String title, List<String> tags) {
        Bookmark bookmark = getById(id);
        if (title != null) bookmark.setTitle(title);
        bookmark.setUpdatedAt(LocalDateTime.now());
        bookmarkMapper.updateById(bookmark);

        if (tags != null) {
            bookmarkTagMapper.delete(new LambdaQueryWrapper<BookmarkTag>()
                    .eq(BookmarkTag::getBookmarkId, id));
            for (String tagName : tags) {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(id);
                tag.setName(tagName.trim());
                bookmarkTagMapper.insert(tag);
            }
        }
    }

    @Override
    public void delete(Long id) {
        getById(id);
        bookmarkMapper.deleteById(id);
        bookmarkTagMapper.delete(new LambdaQueryWrapper<BookmarkTag>()
                .eq(BookmarkTag::getBookmarkId, id));
    }

    @Override
    public void toggleStar(Long id) {
        Bookmark bookmark = getById(id);
        bookmark.setIsStarred(!bookmark.getIsStarred());
        bookmarkMapper.updateById(bookmark);
    }

    @Override
    public List<String> getAllTags() {
        return bookmarkTagMapper.findAllTagNames();
    }
}
