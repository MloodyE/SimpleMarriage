package pl.mloodye.marriage.playerdata;

import lombok.Getter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.UUID;

@Getter
public class PlayerData {

    private final UUID uniqueId;
    private String name;

    private final Instant timeOfFirstJoin;
    private Instant timeOfLastJoin;

    private final PlayerDataCache cache = new PlayerDataCache();

    public PlayerData(UUID uniqueId, String name) {
        this.uniqueId = uniqueId;
        this.name = name;

        this.timeOfFirstJoin = Instant.now();
        this.timeOfLastJoin = Instant.now();
    }

    public PlayerData(ResultSet resultSet) throws SQLException {
        this.uniqueId = UUID.fromString(resultSet.getString("uniqueId"));
        this.name = resultSet.getString("name");

        this.timeOfFirstJoin = Instant.ofEpochMilli(resultSet.getLong("timeOfFirstJoin"));
        this.timeOfLastJoin = Instant.ofEpochMilli(resultSet.getLong("timeOfLastJoin"));
    }

}
