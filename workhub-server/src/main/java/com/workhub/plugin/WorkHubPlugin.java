package com.workhub.plugin;

public interface WorkHubPlugin {
    String getId();
    String getName();
    String getIcon();
    String getRoute();
    boolean isVisible();
    int getOrder();
}
