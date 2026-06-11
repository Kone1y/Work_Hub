package com.workhub.bookmark.plugin;

import com.workhub.plugin.WorkHubPlugin;
import org.springframework.stereotype.Component;

@Component
public class BookmarkPlugin implements WorkHubPlugin {
    @Override
    public String getId() { return "bookmarks"; }

    @Override
    public String getName() { return "书签收藏"; }

    @Override
    public String getIcon() { return "Bookmark"; }

    @Override
    public String getRoute() { return "bookmarks"; }

    @Override
    public boolean isVisible() { return true; }

    @Override
    public int getOrder() { return 1; }
}
