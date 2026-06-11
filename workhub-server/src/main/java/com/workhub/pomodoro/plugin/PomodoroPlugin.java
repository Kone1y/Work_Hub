package com.workhub.pomodoro.plugin;

import com.workhub.plugin.WorkHubPlugin;
import org.springframework.stereotype.Component;

@Component
public class PomodoroPlugin implements WorkHubPlugin {
    @Override public String getId() { return "pomodoro"; }
    @Override public String getName() { return "番茄钟"; }
    @Override public String getIcon() { return "Timer"; }
    @Override public String getRoute() { return "pomodoro"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 3; }
}
