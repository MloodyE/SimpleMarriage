package pl.mloodye.marriage.shared.configuration.serdes.serializers;

import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import lombok.NonNull;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pl.mloodye.marriage.shared.util.ColorUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ItemMetaSerializer implements ObjectSerializer<ItemMeta> {

    private static final char COLOR_CHAR = '\u00A7';
    private static final char ALT_COLOR_CHAR = '&';

    @Override
    public boolean supports(@NonNull Class<? super ItemMeta> type) {
        return ItemMeta.class.isAssignableFrom(type);
    }

    @Override
    public void serialize(@NonNull ItemMeta itemMeta, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        if (itemMeta.hasDisplayName()) data.add("display", ColorUtils.serializeComponentToPrettyString(itemMeta.displayName()), String.class);
        if (itemMeta.hasLore()) data.addCollection("lore", ColorUtils.serializeListOfComponentsToPrettyString(itemMeta.lore()), String.class);

        if (!itemMeta.getEnchants().isEmpty()) {
            data.addAsMap("enchantments", itemMeta.getEnchants(), Enchantment.class, Integer.class);
        }

        if (!itemMeta.getItemFlags().isEmpty()) {
            data.addCollection("flags", itemMeta.getItemFlags(), ItemFlag.class);
        }

        if (itemMeta.hasCustomModelData()) data.add("customModelData", itemMeta.getCustomModelData(), Integer.class);
    }

    @Override
    public ItemMeta deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        String displayName = data.get("display", String.class);
        if (displayName == null) { // legacy
            displayName = data.get("display-name", String.class);
        }

        List<String> lore = data.containsKey("lore")
                ? data.getAsList("lore", String.class)
                : Collections.emptyList();

        Map<Enchantment, Integer> enchantments = data.containsKey("enchantments")
                ? data.getAsMap("enchantments", Enchantment.class, Integer.class)
                : Collections.emptyMap();

        List<ItemFlag> itemFlags = new ArrayList<>(data.containsKey("flags")
                ? data.getAsList("flags", ItemFlag.class)
                : Collections.emptyList());

        if (data.containsKey("item-flags")) { // legacy
            itemFlags.addAll(data.getAsList("item-flags", ItemFlag.class));
        }

        ItemMeta itemMeta = new ItemStack(Material.COBBLESTONE).getItemMeta();
        if (itemMeta == null) {
            throw new IllegalStateException("Cannot extract empty ItemMeta from COBBLESTONE");
        }

        if (displayName != null) itemMeta.displayName(ColorUtils.fixColors(displayName));

        Integer customModelData = data.get("customModelData", Integer.class);
        if (customModelData != null) itemMeta.setCustomModelData(customModelData);

        itemMeta.lore(ColorUtils.fixColors(lore));

        enchantments.forEach((enchantment, level) -> itemMeta.addEnchant(enchantment, level, true));
        itemMeta.addItemFlags(itemFlags.toArray(new ItemFlag[0]));

        return itemMeta;
    }

}