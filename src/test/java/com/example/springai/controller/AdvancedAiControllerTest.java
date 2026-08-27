package com.example.springai.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class AdvancedAiControllerTest {

    @Test
    void featureCatalogDescribesEveryLearningCapability() {
        var controller = new AdvancedAiController(mock(com.example.springai.service.AdvancedAiService.class));

        assertEquals(12, controller.features().size());
        assertEquals("memory", controller.features().get(0).get("name"));
        assertEquals("observability", controller.features().get(11).get("name"));
    }
}
