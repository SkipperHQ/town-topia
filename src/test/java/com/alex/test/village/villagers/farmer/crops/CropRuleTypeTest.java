package com.alex.test.village.villagers.farmer.crops;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pure regression test for the crop-definition JSON "type" discriminator
 * parsing (e.g. {@code "dynamicvillages:age_property"} -> {@code "age_property"}).
 * The rest of {@code CropDefinitionParser}/{@code CropDefinitionRegistry}
 * resolves real Minecraft items/blocks and is instead proven end-to-end by
 * the headless {@code farmer_custom_crop} mctest scenario, since this
 * project's plain-JUnit {@code test} source set has no Minecraft classes on
 * its classpath (see TESTING.md / the mctest skill).
 */
class CropRuleTypeTest {

    @Test
    void stripsNamespaceWhenPresent() {
        assertEquals("age_property", CropRuleType.path("dynamicvillages:age_property"));
        assertEquals("near_water", CropRuleType.path("modid:near_water"));
    }

    @Test
    void leavesBareDiscriminatorUnchanged() {
        assertEquals("stack_height", CropRuleType.path("stack_height"));
    }
}
