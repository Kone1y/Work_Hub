package com.workhub.plugin;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class PluginRegistry {

    private final List<WorkHubPlugin> plugins;

    public PluginRegistry(List<WorkHubPlugin> pluginBeans) {
        this.plugins = new ArrayList<>(pluginBeans);
    }

    @PostConstruct
    public void init() {
        plugins.sort(Comparator.comparingInt(WorkHubPlugin::getOrder));
    }

    public List<WorkHubPlugin> getAllPlugins() {
        return plugins.stream()
                .filter(WorkHubPlugin::isVisible)
                .toList();
    }
}
