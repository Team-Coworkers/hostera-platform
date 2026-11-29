package com.teamcoworkers.hostera.platform.shared.interfaces.rest;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HealthControllerTest {
    @Test
    void answersJsonOnlyWhenTheRequestAcceptsOnlyJson() {
        assertThat(HealthController.wantsJson("application/json")).isTrue();
        assertThat(HealthController.wantsJson("application/json, text/plain")).isFalse();
        assertThat(HealthController.wantsJson("*/*")).isFalse();
        assertThat(HealthController.wantsJson(null)).isFalse();
    }
}
