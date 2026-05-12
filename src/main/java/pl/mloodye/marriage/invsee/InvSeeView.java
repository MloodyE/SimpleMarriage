package pl.mloodye.marriage.invsee;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import pl.mloodye.marriage.SimpleMarriagePlugin;
import pl.mloodye.marriage.configuration.view.InvSeeViewConfiguration;
import pl.mloodye.marriage.shared.itemstack.ItemStackBuilder;
import pl.mloodye.marriage.shared.util.ColorUtils;

public class InvSeeView implements Listener {

    private final InvSeeViewConfiguration viewConfiguration;

    public InvSeeView(SimpleMarriagePlugin plugin) {
        this.viewConfiguration = plugin.getInvSeeViewConfiguration();

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public Inventory get(Player partner) {
        final Inventory inventory = Bukkit.createInventory(new InvSeeViewHolder(), 54, ColorUtils.fixColors(this.viewConfiguration.getMainSection().getViewTitle()));

        final PlayerInventory partnerInventory = partner.getInventory();
        inventory.setItem(0, partnerInventory.getHelmet());
        inventory.setItem(1, partnerInventory.getChestplate());
        inventory.setItem(2, partnerInventory.getLeggings());
        inventory.setItem(3, partnerInventory.getBoots());
        inventory.setItem(8, partnerInventory.getItemInOffHand());

        for (int i = 0; i < 27; i++) inventory.setItem(9 + i, partnerInventory.getItem(i + 9));
        for (int i = 0; i < 9; i++) inventory.setItem(36 + i, partnerInventory.getItem(i));

        final ItemStack blackGlass = ItemStackBuilder.of(Material.BLACK_STAINED_GLASS_PANE).build();
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, blackGlass);
        }

        return inventory;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        final Inventory inventory = event.getInventory();
        final InventoryHolder inventoryHolder = inventory.getHolder();
        if (inventory.getLocation() != null || !(inventoryHolder instanceof InvSeeViewHolder)) return;

        event.setCancelled(true);
    }

}
