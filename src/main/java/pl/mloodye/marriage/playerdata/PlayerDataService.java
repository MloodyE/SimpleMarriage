package pl.mloodye.marriage.playerdata;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class PlayerDataService {

    private final PlayerDataStorage playerDataStorage;
    private final PlayerDataRepository playerDataRepository;

    public PlayerData create(UUID uniqueId, String name) {
        final PlayerData playerData = new PlayerData(uniqueId, name);

        this.playerDataStorage.add(playerData);
        this.playerDataRepository.save(playerData, true);
        return playerData;
    }

}
