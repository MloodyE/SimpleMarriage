package pl.mloodye.marriage.shared.itemstack;

import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import pl.mloodye.marriage.shared.util.ColorUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@AllArgsConstructor
public class ItemStackBuilder {

    private static final ItemFlag[] ALL_FLAGS = new ItemFlag[]{
            ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES,
            ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_DESTROYS,
            ItemFlag.HIDE_PLACED_ON,
            ItemFlag.HIDE_ARMOR_TRIM,
    };

    private final ItemStack itemStack;

    public static ItemStackBuilder of(Material material) {
        return new ItemStackBuilder(new ItemStack(material));
    }
    public static ItemStackBuilder of(Material material, int amount) {
        return new ItemStackBuilder(new ItemStack(material, amount));
    }

    public static ItemStackBuilder of(ItemStack itemStack) {
        return new ItemStackBuilder(itemStack.clone());
    }
    public static ItemStackBuilder of(ItemStack itemStack, boolean clone) {
        return new ItemStackBuilder(clone ? itemStack.clone() : itemStack);
    }

    public ItemStackBuilder transform(Consumer<ItemStack> consumer) {
        consumer.accept(this.itemStack);
        return this;
    }
    public ItemStackBuilder transformMeta(Consumer<ItemMeta> consumer) {
        final ItemMeta itemMeta = this.itemStack.getItemMeta();
        if (itemMeta == null) return this;

        consumer.accept(itemMeta);

        this.itemStack.setItemMeta(itemMeta);
        return this;
    }

    public ItemStackBuilder setAmount(int amount) {
        return this.transform(itemStack -> itemStack.setAmount(amount));
    }
    public ItemStackBuilder addEnchantment(Enchantment enchantment, int level) {
        return this.transform(itemStack -> {
            itemStack.addUnsafeEnchantment(enchantment, level);
        });
    }
    public ItemStackBuilder clearEnchantments() {
        return this.transform(itemStack -> itemStack.getEnchantments().keySet().forEach(itemStack::removeEnchantment));
    }

    public ItemStackBuilder setDisplayName(String displayName) {
        return this.transformMeta(itemMeta -> {

            itemMeta.displayName(ColorUtils.fixColors(displayName));
        });
    }

    public ItemStackBuilder setLore(List<String> lore) {
        return this.transformMeta(itemMeta -> {
            itemMeta.lore(ColorUtils.fixColors(lore));
        });
    }
    public ItemStackBuilder appendLore(List<String> lore) {
        return this.transformMeta(itemMeta -> {
            final List<Component> loreFromItem = itemMeta.lore() == null ? new ArrayList<>() : new ArrayList<>(itemMeta.lore());
            for (String line : lore) loreFromItem.add(ColorUtils.fixColors(line));

            itemMeta.lore(loreFromItem);
        });
    }
    public ItemStackBuilder clearLore() {
        return this.transformMeta(itemMeta -> itemMeta.lore(new ArrayList<>()));
    }

    public ItemStackBuilder addItemFlags(ItemFlag... flags) {
        return this.transformMeta(itemMeta -> {
            itemMeta.addItemFlags(flags);
        });
    }
    public ItemStackBuilder removeItemFlags(ItemFlag... flags) {
        return transformMeta(itemMeta -> {
            itemMeta.removeItemFlags(flags);
        });
    }

    public ItemStackBuilder hideAttributes() {
        addItemFlags(ItemFlag.values());
        return this;
    }
    public ItemStackBuilder showAttributes() {
        return removeItemFlags(ItemFlag.values());
    }

    public ItemStackBuilder setLeatherColor(Color color) {
        return transform(itemStack -> {
            final Material itemStackType = this.itemStack.getType();
            switch (itemStackType) {
                case LEATHER_BOOTS, LEATHER_CHESTPLATE, LEATHER_HELMET, LEATHER_LEGGINGS -> {
                    final LeatherArmorMeta armorMeta = (LeatherArmorMeta) itemStack.getItemMeta();
                    armorMeta.setColor(color);
                    itemStack.setItemMeta(armorMeta);
                }
            }
        });
    }
    public ItemStackBuilder setUnbreakable(boolean unbreakable) {
        return transformMeta(itemMeta -> itemMeta.setUnbreakable(unbreakable));
    }
    public ItemStackBuilder setCustomModelData(int customModelData) {
        return transformMeta(itemMeta -> {
            itemMeta.setCustomModelData(customModelData);
        });
    }

    public ItemStack build() {
        return this.itemStack;
    }

}
