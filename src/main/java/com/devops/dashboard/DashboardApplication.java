
package com.devops.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.lang.management.ManagementFactory;

@SpringBootApplication
@RestController
public class DashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardApplication.class, args);
    }

    @GetMapping("/api/status")
    public Map<String, Object> status() {

        Runtime runtime = Runtime.getRuntime();

        long usedMemory =
            runtime.totalMemory() - runtime.freeMemory();

        return Map.of(
            "status", "Online",
            "platform", "AWS EC2",
            "application", "DevOps Dashboard",
            "version", "1.0.0",
            "javaVersion", System.getProperty("java.version"),
            "memoryMB", usedMemory / (1024 * 1024),
            "uptimeSeconds",
            ManagementFactory.getRuntimeMXBean().getUptime() / 1000
        );
    }
}

