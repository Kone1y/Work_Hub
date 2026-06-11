package com.workhub.scraper.plugin;

import com.workhub.plugin.WorkHubPlugin;
import org.springframework.stereotype.Component;

@Component
public class ScraperPlugin implements WorkHubPlugin {
    @Override public String getId() { return "scraper"; }
    @Override public String getName() { return "网页爬虫"; }
    @Override public String getIcon() { return "Connection"; }
    @Override public String getRoute() { return "scraper"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 4; }
}
