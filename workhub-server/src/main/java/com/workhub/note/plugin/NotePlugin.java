package com.workhub.note.plugin;

import com.workhub.plugin.WorkHubPlugin;
import org.springframework.stereotype.Component;

@Component
public class NotePlugin implements WorkHubPlugin {
    @Override public String getId() { return "notes"; }
    @Override public String getName() { return "智能笔记"; }
    @Override public String getIcon() { return "Notebook"; }
    @Override public String getRoute() { return "notes"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 2; }
}
