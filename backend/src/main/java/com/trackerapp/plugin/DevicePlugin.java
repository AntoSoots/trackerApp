package com.trackerapp.plugin;

import java.util.List;

/**
 * Core plugin interface for IoT device integrations.
 * Implement this interface to add a new device without touching core logic.
 *
 * <p>Plugin Registration: Add a Spring {@code @Component} annotation to your
 * implementation and it will be automatically discovered by {@link DevicePluginRegistry}.
 */
public interface DevicePlugin {

    /**
     * Unique identifier for this device type (e.g., "HUAWEI_GT5_PRO").
     */
    String getDeviceId();

    /**
     * Human-readable device name.
     */
    String getDeviceName();

    /**
     * Fetch the latest readings from the device.
     *
     * @return list of device readings (may be empty if no new data)
     */
    List<DeviceReading> fetchReadings();

    /**
     * Returns true if this plugin is currently available/connected.
     */
    boolean isAvailable();
}
