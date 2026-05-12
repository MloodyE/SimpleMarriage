package pl.mloodye.marriage.domain;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.configuration.PluginConfiguration;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;

@RequiredArgsConstructor
public class MarriageListener implements Listener {

    private final PluginConfiguration pluginConfiguration;
    private final MessagesConfiguration messagesConfiguration;

    private final MarriageStorage marriageStorage;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();

        final Marriage playerMarriage = this.marriageStorage.get(player.getUniqueId());
        if (playerMarriage == null || !this.messagesConfiguration.getJoinLeaveSection().isEnabled()) return;

        final Player playerPartner = playerMarriage.getPartner(player);
        if (playerPartner == null) return;

        this.messagesConfiguration.getJoinLeaveSection().getWhenPartnerJoined().send(playerPartner, new PlaceholderSet()
                .addPlaceholder("{PLAYER_NAME}", player.getName())
        );
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        final Marriage playerMarriage = this.marriageStorage.get(player.getUniqueId());
        if (playerMarriage == null || !this.messagesConfiguration.getJoinLeaveSection().isEnabled()) return;

        final Player playerPartner = playerMarriage.getPartner(player);
        if (playerPartner == null) return;

        this.messagesConfiguration.getJoinLeaveSection().getWhenPartnerLeaved().send(playerPartner, new PlaceholderSet()
                .addPlaceholder("{PLAYER_NAME}", player.getName())
        );
    }

}
