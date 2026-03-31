package com.trackerapp.plugin;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Central registry that auto-discovers all {@link DevicePlugin} Spring beans.
 * New plugins are registered simply by annotating them with {@code @Component}.
 */
@Component
public class DevicePluginRegistry {

    private final Map<String, DevicePlugin> plugins;

    public DevicePluginRegistry(List<DevicePlugin> pluginList) {
        this.plugins = pluginList.stream()
            .collect(Collectors.toUnmodifiableMap(
                DevicePlugin::getDeviceId,
                Function.identity()
            ));
    }

    public Optional<DevicePlugin> getPlugin(String deviceId) {
        return Optional.ofNullable(plugins.get(deviceId));
    }

    public List<DevicePlugin> getAllPlugins() {
        return List.copyOf(plugins.values());
    }

    public List<DevicePlugin> getAvailablePlugins() {
        return plugins.values().stream()
            .filter(DevicePlugin::isAvailable)
            .toList();
    }
}
