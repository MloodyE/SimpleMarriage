package pl.mloodye.marriage.playerdata;

import com.google.gson.reflect.TypeToken;
import pl.mloodye.marriage.database.Database;
import pl.mloodye.marriage.database.DatabaseQuery;
import pl.mloodye.marriage.database.DatabaseQueue;
import pl.mloodye.marriage.database.query.QueryBuilder;
import pl.mloodye.marriage.shared.logger.FastLogger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

public class PlayerDataRepository {

    private final String tableName = "simple-marriage_players";

    private final Database database;
    private final DatabaseQueue databaseQueue;
    private final PlayerDataStorage playerDataStorage;

    public PlayerDataRepository(Database database, DatabaseQueue databaseQueue, PlayerDataStorage playerDataStorage) {
        this.database = database;
        this.databaseQueue = databaseQueue;
        this.playerDataStorage = playerDataStorage;

        this.initialize();
        this.load();
    }

    public void initialize() {
        try (Connection connection = this.database.getConnection()) {
            if (connection == null) {
                FastLogger.error("[PlayerDataRepository] Brak połączenia z bazą danych!");
                return;
            }

            QueryBuilder.createTable(this.tableName, this.database.getDatabaseType())
                    .column("uniqueId", String.class, true)
                    .column("name", String.class)
                    .column("timeOfFirstJoin", Long.class)
                    .column("timeOfLastJoin", Long.class)
                    .build().executeUpdate(connection);

        } catch (SQLException exception) {
            FastLogger.error("[PlayerDataRepository] Wystąpił błąd podczas inicjalizacji!");
            FastLogger.error("[PlayerDataRepository] Wiadomość: " + exception.getMessage());
        }
    }

    public void load() {
        try (Connection connection = this.database.getConnection()) {
            if (connection == null) {
                FastLogger.error("[PlayerDataRepository] Brak połączenia z bazą danych!");
                return;
            }

            QueryBuilder.select(this.tableName).build().executeQuery(connection, resultSet -> {
                while (resultSet.next()) {
                    final PlayerData playerData = new PlayerData(resultSet);
                    this.playerDataStorage.add(playerData);
                }
            });

        } catch (SQLException exception) {
            FastLogger.error("[PlayerDataRepository] Wystąpił błąd podczas ładowania danych!");
            FastLogger.error("[PlayerDataRepository] Wiadomość: " + exception.getMessage());
        }
    }

    public void save(PlayerData playerData, boolean priority) {
        if (priority) this.databaseQueue.enqueuePriority(this.buildUpsert(playerData));
        else this.databaseQueue.enqueue(this.buildUpsert(playerData));
    }

    private DatabaseQuery buildUpsert(PlayerData data) {
        return QueryBuilder.upsert(this.tableName, this.database.getDatabaseType())
                .set("uniqueId", data.getUniqueId().toString())
                .set("name", data.getName())
                .set("timeOfFirstJoin", data.getTimeOfFirstJoin().toEpochMilli())
                .set("timeOfLastJoin", data.getTimeOfLastJoin().toEpochMilli())
                .build();
    }

}
