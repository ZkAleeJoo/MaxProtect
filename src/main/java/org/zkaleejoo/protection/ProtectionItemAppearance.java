package org.zkaleejoo.protection;

import java.util.List;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.zkaleejoo.utils.MessageUtils;

public record ProtectionItemAppearance(String displayName, Component nameOverride, List<Component> loreOverride) {

    public static String templateName(ItemStack block) {
        ItemMeta meta = block.getItemMeta();
        Component name = meta.displayName();
        if (name == null && meta.hasItemName()) {
            name = meta.itemName();
        }
        if (name == null) {
            return null;
        }
        // Menus and placeholders use legacy text. The item itself keeps its original component.
        String label = MessageUtils.toLegacyText(name);
        return label.isBlank() ? block.getType().name() : label;
    }

    public static ProtectionItemAppearance read(ConfigurationSection yaml, ItemStack block, String id,
            int radius, double price, List<String> defaultLore) {
        String configuredName = yaml.getString("protection.display-name", yaml.getString("display-name"));
        String displayName = configuredName == null ? templateName(block) : configuredName;
        if (displayName == null || displayName.isBlank()) {
            return null;
        }
        Component nameOverride = configuredName == null ? null : MessageUtils.getColoredMessage(configuredName);
        List<String> lore = selectLoreTemplate(yaml, block.getItemMeta().hasLore(), defaultLore);
        if (lore == null) {
            return new ProtectionItemAppearance(displayName, nameOverride, null);
        }
        List<Component> renderedLore = lore.stream()
                .map(line -> line.replace("%id%", id)
                        .replace("%display_name%", displayName)
                        .replace("%material%", block.getType().name())
                        .replace("%price%", String.valueOf(price))
                        .replace("%radius%", String.valueOf(radius)))
                .map(MessageUtils::getColoredMessage)
                .toList();
        return new ProtectionItemAppearance(displayName, nameOverride, renderedLore);
    }

    // A null template leaves the block's native lore components intact.
    static List<String> selectLoreTemplate(ConfigurationSection yaml, boolean blockHasLore, List<String> defaultLore) {
        if (!yaml.contains("item.lore") && blockHasLore) {
            return null;
        }
        List<String> configured = yaml.getStringList("item.lore");
        return configured.isEmpty() ? defaultLore : configured;
    }

    public ItemStack buildItem(ItemStack template, int amount, NamespacedKey idKey, String id,
            NamespacedKey radiusKey, int radius) {
        ItemStack item = template.clone();
        item.setAmount(amount);
        ItemMeta meta = item.getItemMeta();
        if (nameOverride != null) {
            meta.displayName(nameOverride);
        }
        if (loreOverride != null) {
            meta.lore(loreOverride);
        }
        meta.getPersistentDataContainer().set(idKey, PersistentDataType.STRING, id);
        meta.getPersistentDataContainer().set(radiusKey, PersistentDataType.INTEGER, radius);
        item.setItemMeta(meta);
        return item;
    }
}
