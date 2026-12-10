
package com.devops.dashboard;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DashboardApplicationTest {

    @Test
    void testApplicationStatus() {

        DashboardApplication app =
            new DashboardApplication();

        Map<String, Object> response = app.status();

        assertEquals("Online", response.get("status"));
    }

    @Test
    void testApplicationVersion() {

        DashboardApplication app =
            new DashboardApplication();

        assertEquals("1.0.0",
            app.status().get("version"));
    }

    @Test
    void testCloudPlatform() {

        DashboardApplication app =
            new DashboardApplication();

        assertEquals("AWS EC2",
            app.status().get("platform"));
    }
}

