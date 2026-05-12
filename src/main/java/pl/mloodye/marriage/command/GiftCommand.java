package pl.mloodye.marriage.command;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.configuration.PluginConfiguration;
import pl.mloodye.marriage.domain.Marriage;
import pl.mloodye.marriage.domain.MarriageStorage;
import pl.mloodye.marriage.shared.notification.NotificationDispatcher;
import pl.mloodye.marriage.shared.notification.NotificationType;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;

import java.util.HashMap;

@RequiredArgsConstructor
@Command(name = "gift")
public class GiftCommand {

    private final PluginConfiguration pluginConfiguration;
    private final MessagesConfiguration messagesConfiguration;

    private final MarriageStorage marriageStorage;

    @Execute
    public void onExecute(@Context Player player) {
        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        final Player partner = marriage.getPartner(player);
        if (partner == null) {
            this.messagesConfiguration.getPartnerIsOffline().send(player);
            return;
        }

        if (player.getLocation().distance(partner.getLocation()) > this.pluginConfiguration.getInteractionMaxDistance()) {
            this.messagesConfiguration.getPartnerIsTooFarAway().send(player);
            return;
        }

        final PlayerInventory playerInventory = player.getInventory();
        final ItemStack itemInHand = playerInventory.getItemInMainHand();
        if (itemInHand.getType() == Material.AIR || itemInHand.getType() == Material.VOID_AIR) {
            this.messagesConfiguration.getGiftNoItemInHand().send(player);
            return;
        }

        final String itemName = itemInHand.getType().name().toLowerCase().replace("_", " ");
        final HashMap<Integer, ItemStack> leftover = partner.getInventory().addItem(itemInHand);
        if (!leftover.isEmpty()) {
            this.messagesConfiguration.getGiftPartnerInventoryFull().send(player);
            return;
        }

        playerInventory.setItemInMainHand(null);

        this.messagesConfiguration.getGiftSent().send(player, new PlaceholderSet()
                .addPlaceholder("{PLAYER_NAME}", partner.getName())
                .addPlaceholder("{ITEM}", itemName)
        );

        this.messagesConfiguration.getGiftReceived().send(partner, new PlaceholderSet()
                .addPlaceholder("{PLAYER_NAME}", player.getName())
                .addPlaceholder("{ITEM}", itemName)
        );

    }

}
