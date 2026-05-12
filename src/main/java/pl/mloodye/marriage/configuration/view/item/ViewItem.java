package pl.mloodye.marriage.configuration.view.item;

import eu.okaeri.configs.OkaeriConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

@Getter
@AllArgsConstructor
public class ViewItem extends OkaeriConfig {

    private int slot;
    private ItemStack icon;

    public void setup(Inventory inventory) {
        inventory.setItem(slot, icon);
    }

}
