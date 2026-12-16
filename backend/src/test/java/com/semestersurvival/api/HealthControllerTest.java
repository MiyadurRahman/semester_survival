package com.semestersurvival.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

class HealthControllerTest {

    @Test
    void healthSaysOk() {
        Map<String, String> response = new HealthController().health();

        assertThat(response).containsEntry("status", "ok");
        assertThat(response).containsEntry("game", "Semester Survival");
    }
}
