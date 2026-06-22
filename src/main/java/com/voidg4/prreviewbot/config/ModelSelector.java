package com.voidg4.prreviewbot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * This class is responsible for selecting the appropriate model based on the available RAM in the system.
 * It checks the available RAM and selects a model accordingly, logging the selection process.
 */
@Slf4j
@Component
public class ModelSelector {

    /**
     * Selects the appropriate model based on the available RAM in the system.
     * @return The name of the selected model.
     */
    public String selectModel() {
        long availableRamGb = getAvailableRamGb();
        log.info("Available RAM: {}GB", availableRamGb);

        if (availableRamGb >= 32) {
            log.info("Selected model: qwen2.5-coder:14b");
            return "qwen2.5-coder:14b";
        } else if (availableRamGb >= 16) {
            log.info("Selected model: qwen2.5-coder:3b");
            return "qwen2.5-coder:3b";
        } else {
            log.warn("Low RAM detected ({}GB). Review quality may be reduced.", availableRamGb);
            return "qwen2.5-coder:3b";
        }
    }

    private long getAvailableRamGb() {
        Runtime runtime = Runtime.getRuntime();
        long freeMemoryBytes = runtime.freeMemory() +
                (runtime.maxMemory() - runtime.totalMemory());
        return freeMemoryBytes / (1024 * 1024 * 1024);
    }
}