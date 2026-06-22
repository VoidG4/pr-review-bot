package com.voidg4.prreviewbot.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ModelSelector {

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