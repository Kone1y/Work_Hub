package com.workhub.plugin;

import com.workhub.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plugins")
@RequiredArgsConstructor
public class PluginController {

    private final PluginRegistry pluginRegistry;

    @GetMapping
    public R<List<WorkHubPlugin>> listPlugins() {
        return R.ok(pluginRegistry.getAllPlugins());
    }
}
