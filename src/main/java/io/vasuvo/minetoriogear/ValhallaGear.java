package io.vasuvo.minetoriogear;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/** Recognises gear that is an ordinary tool, weapon or armour piece apart from ValhallaMMO's stats. */
final class ValhallaGear {

    private static final String NAMESPACE = "valhallammo";
    private static final NamespacedKey CRAFTED = key("neutral_quality");
    private static final NamespacedKey QUALITY = key("quality_smithing");
    private static final NamespacedKey DURABILITY = key("durability");
    private static final NamespacedKey MAX_DURABILITY = key("max_durability");

    private ValhallaGear() {}

    private static NamespacedKey key(String name) {
        return new NamespacedKey(NAMESPACE, name);
    }

    static boolean isGear(ItemStack item) {
        return item != null && item.getType().getMaxDurability() > 0;
    }

    /**
     * Whether it may stand in for the vanilla item. Left out: enchanted, renamed and worn gear (Minetorio doesn't
     * take those in vanilla either), weapons that only borrow a vanilla look (a golden dagger is a golden
     * sword with a name and a model), and anything another plugin has marked.
     */
    static boolean replacesVanilla(ItemStack item) {
        if (!isGear(item) || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer data = meta.getPersistentDataContainer();
        if (!data.has(CRAFTED) || data.getKeys().stream().anyMatch(key -> !key.getNamespace().equals(NAMESPACE))) {
            return false;
        }
        return !meta.hasCustomName() && !meta.hasItemName() && !meta.hasCustomModelDataComponent() && !meta.hasItemModel()
            && !meta.hasEnchants()
            && !(meta instanceof Damageable damageable && damageable.hasDamage())
            && number(data, DURABILITY) >= number(data, MAX_DURABILITY);
    }

    /** Smithing quality, to use up the worst piece first. */
    static int quality(ItemStack item) {
        return number(item.getItemMeta().getPersistentDataContainer(), QUALITY);
    }

    private static int number(PersistentDataContainer data, NamespacedKey key) {
        return data.has(key, PersistentDataType.INTEGER) ? data.get(key, PersistentDataType.INTEGER) : 0;
    }
}
