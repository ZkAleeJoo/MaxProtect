package org.zkaleejoo.protection;

import java.util.List;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProtectionItemAppearanceTest {

    private final YamlConfiguration yaml = new YamlConfiguration();
    private final List<String> defaults = List.of("Radius: %radius%");

    @Test
    void inheritsNativeLoreWhenThereIsNoOverride() {
        assertNull(ProtectionItemAppearance.selectLoreTemplate(yaml, true, defaults));
    }

    @Test
    void usesDefaultLoreForAnUndecoratedBlock() {
        assertEquals(defaults, ProtectionItemAppearance.selectLoreTemplate(yaml, false, defaults));
    }

    @Test
    void existingLoreOverrideTakesPriorityOverTheDecoratedBlock() {
        List<String> custom = List.of("&bVIP", "", "Stone: %id%");
        yaml.set("item.lore", custom);
        assertEquals(custom, ProtectionItemAppearance.selectLoreTemplate(yaml, true, defaults));
    }

    @Test
    void explicitlyEmptyLegacyLoreStillSelectsTheDefaultTemplate() {
        yaml.set("item.lore", List.of());
        assertEquals(defaults, ProtectionItemAppearance.selectLoreTemplate(yaml, true, defaults));
    }
}
