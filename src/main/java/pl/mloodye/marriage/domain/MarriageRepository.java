package pl.mloodye.marriage.domain;

import pl.mloodye.marriage.database.Database;
import pl.mloodye.marriage.database.DatabaseQuery;
import pl.mloodye.marriage.database.DatabaseQueue;
import pl.mloodye.marriage.database.query.QueryBuilder;
import pl.mloodye.marriage.shared.logger.FastLogger;
import pl.mloodye.marriage.shared.util.LocationUtils;

import java.sql.Connection;
import java.sql.SQLException;

public class MarriageRepository {

    private final String tableName = "simple-marriage_marriages";

    private final Database database;
    private final DatabaseQueue databaseQueue;
    private final MarriageStorage marriageStorage;

    public MarriageRepository(Database database, DatabaseQueue databaseQueue, MarriageStorage marriageStorage) {
        this.database = database;
        this.databaseQueue = databaseQueue;
        this.marriageStorage = marriageStorage;

        this.initialize();
        this.load();
    }

    public void initialize() {
        try (Connection connection = this.database.getConnection()) {
            if (connection == null) {
                FastLogger.error("[MarriageRepository] Brak połączenia z bazą danych!");
                return;
            }

            QueryBuilder.createTable(this.tableName, this.database.getDatabaseType())
                    .column("partnerOne", String.class, true)
                    .column("partnerTwo", String.class)
                    .column("timeOfCreation", Long.class)
                    .column("homeLocation", String.class)
                    .build().executeUpdate(connection);

        } catch (SQLException exception) {
            FastLogger.error("[MarriageRepository] Wystąpił błąd podczas inicjalizacji!");
            FastLogger.error("[MarriageRepository] Wiadomość: " + exception.getMessage());
        }
    }

    public void load() {
        try (Connection connection = this.database.getConnection()) {
            if (connection == null) {
                FastLogger.error("[MarriageRepository] Brak połączenia z bazą danych!");
                return;
            }

            QueryBuilder.select(this.tableName).build().executeQuery(connection, resultSet -> {
                while (resultSet.next()) {
                    final Marriage marriage = new Marriage(resultSet);
                    this.marriageStorage.add(marriage);
                }
            });

        } catch (SQLException exception) {
            FastLogger.error("[MarriageRepository] Wystąpił błąd podczas ładowania danych!");
            FastLogger.error("[MarriageRepository] Wiadomość: " + exception.getMessage());
        }
    }

    public void save(Marriage marriage, boolean priority) {
        if (priority) this.databaseQueue.enqueuePriority(this.buildUpsert(marriage));
        else this.databaseQueue.enqueue(this.buildUpsert(marriage));
    }

    public void delete(Marriage marriage) {
        this.databaseQueue.enqueue(QueryBuilder.delete(this.tableName)
                .where("partnerOne", marriage.getPartnerOne().toString())
                .where("partnerTwo", marriage.getPartnerTwo().toString())
                .build());
    }

    private DatabaseQuery buildUpsert(Marriage marriage) {
        return QueryBuilder.upsert(this.tableName, this.database.getDatabaseType())
                .set("partnerOne", marriage.getPartnerOne().toString())
                .set("partnerTwo", marriage.getPartnerTwo().toString())
                .set("timeOfCreation", marriage.getTimeOfCreation().toEpochMilli())
                .set("homeLocation", LocationUtils.serialize(marriage.getHomeLocation()))
                .build();
    }

}
