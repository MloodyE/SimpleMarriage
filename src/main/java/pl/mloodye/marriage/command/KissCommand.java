package pl.mloodye.marriage.command;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.configuration.PluginConfiguration;
import pl.mloodye.marriage.domain.Marriage;
import pl.mloodye.marriage.domain.MarriageStorage;
import pl.mloodye.marriage.shared.notification.NotificationDispatcher;
import pl.mloodye.marriage.shared.notification.NotificationType;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;

@RequiredArgsConstructor
@Command(name = "kiss")
public class KissCommand {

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

        final World world = player.getWorld();
        world.spawnParticle(Particle.HEART, player.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5);
        world.spawnParticle(Particle.HEART, partner.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5);

        this.messagesConfiguration.getKissSent().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", partner.getName()));
        this.messagesConfiguration.getKissReceived().send(partner, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", player.getName()));
    }

}
