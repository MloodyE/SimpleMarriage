package pl.mloodye.marriage.teleport;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import pl.mloodye.marriage.SimpleMarriagePlugin;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.shared.notification.NotificationDispatcher;
import pl.mloodye.marriage.shared.notification.NotificationType;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;
import pl.mloodye.marriage.shared.util.LocationUtils;

import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class TeleportService {

    private final SimpleMarriagePlugin plugin;
    private final MessagesConfiguration messagesConfiguration;

    public void create(Player player, Location destinationLocation, int seconds, Runnable onComplete) {
        final Location startLocation = player.getLocation().clone();
        final AtomicInteger remaining = new AtomicInteger(seconds);

        this.messagesConfiguration.getTeleportCountdown().send(player, new PlaceholderSet()
                .addPlaceholder("{SECONDS}", ""+seconds)
        );

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    this.cancel();
                    return;
                }

                if (!LocationUtils.compareLocations(startLocation, player.getLocation())) {
                    this.cancel();

                    messagesConfiguration.getTeleportCancelled().send(player);
                    return;
                }

                if (remaining.decrementAndGet() <= 0) {
                    this.cancel();

                    player.teleport(destinationLocation);
                    onComplete.run();
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

}
