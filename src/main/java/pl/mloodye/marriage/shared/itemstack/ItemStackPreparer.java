package pl.mloodye.marriage.shared.itemstack;

import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;
import pl.mloodye.marriage.shared.util.ColorUtils;

import java.util.ArrayList;
import java.util.List;

public class ItemStackPreparer {

    public static ItemStack prepare(ItemStack itemToPrepare, PlaceholderSet placeholderSet) {
        if (itemToPrepare == null || !itemToPrepare.hasItemMeta()) return itemToPrepare;

        final ItemMeta itemMeta = itemToPrepare.getItemMeta();
        if (itemMeta.hasDisplayName()) itemMeta.displayName(getPreparedDisplayName(itemToPrepare, placeholderSet));

        if (itemMeta.hasLore()) itemMeta.lore(getPreparedLore(itemToPrepare, placeholderSet));

        itemToPrepare.setItemMeta(itemMeta);
        return itemToPrepare;

    }

    private static Component getPreparedDisplayName(ItemStack itemToPrepare, PlaceholderSet placeholderSet) {
        final ItemMeta itemMeta = itemToPrepare.getItemMeta();

        final Component originalDisplayName = itemMeta.displayName();
        final String serializedDisplayName = ColorUtils.serializeComponent(originalDisplayName);

        return ColorUtils.fixColors(placeholderSet.prepareAndGetResult(serializedDisplayName));
    }
    private static List<Component> getPreparedLore(ItemStack itemToPrepare, PlaceholderSet placeholderSet) {
        final ItemMeta itemMeta = itemToPrepare.getItemMeta();

        final List<Component> output = new ArrayList<>();
        for (Component originalLoreLine : itemMeta.lore()) {
            final String serializedLoreLine = ColorUtils.serializeComponent(originalLoreLine);

            output.add(ColorUtils.fixColors(placeholderSet.prepareAndGetResult(serializedLoreLine)));
        }

        return output;
    }

}
