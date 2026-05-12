package pl.mloodye.marriage.playerdata;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@RequiredArgsConstructor
public class PlayerDataListener implements Listener {

    private final PlayerDataStorage playerDataStorage;
    private final PlayerDataRepository playerDataRepository;
    private final PlayerDataService playerDataService;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();

        if (this.playerDataStorage.contains(player.getUniqueId())) return;
        this.playerDataService.create(player.getUniqueId(), player.getName());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        if (!this.playerDataStorage.contains(player.getUniqueId())) return;

        final PlayerData playerData = this.playerDataStorage.get(player.getUniqueId());
        this.playerDataRepository.save(playerData, false);
    }

}
