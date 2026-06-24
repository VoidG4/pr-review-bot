package com.voidg4.prreviewbot.config;

import com.sun.management.OperatingSystemMXBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;

/**
 * This class is responsible for selecting the appropriate model based on the available RAM in the system.
 * It checks the available RAM and selects a model accordingly, logging the selection process.
 */
@Slf4j
@Component
public class ModelSelector {

    /**
     * Selects the appropriate model based on the total system RAM.
     * @return the name of the selected model
     */
    public String selectModel() {
        long totalRamGb = getTotalSystemRamGb();
        log.info("Total System RAM detected: {}GB", totalRamGb);

        if (totalRamGb >= 30) {
            log.info("Selected model: qwen2.5-coder:14b");
            return "qwen2.5-coder:14b";
        } else if (totalRamGb >= 14) {
            log.info("Selected model: qwen2.5-coder:3b");
            return "qwen2.5-coder:14b";
        } else {
            log.warn("Low RAM detected ({}GB). Review quality may be reduced.", totalRamGb);
            return "qwen2.5-coder:3b";
        }
    }

    private long getTotalSystemRamGb() {
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        long totalPhysicalMemoryBytes = osBean.getTotalMemorySize();
        return totalPhysicalMemoryBytes / (1024 * 1024 * 1024);
    }
}