package pl.mloodye.marriage.database.query;

import lombok.RequiredArgsConstructor;
import pl.mloodye.marriage.database.DatabaseQuery;
import pl.mloodye.marriage.database.DatabaseType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QueryBuilder {

    public static CreateTable createTable(String tableName, DatabaseType databaseType) { return new CreateTable(tableName, databaseType); }
    public static Upsert upsert(String tableName, DatabaseType databaseType) { return new Upsert(tableName, databaseType); }
    public static Update update(String tableName) { return new Update(tableName); }
    public static Select select(String tableName) { return new Select(tableName); }
    public static Delete delete(String tableName) { return new Delete(tableName); }

    @RequiredArgsConstructor
    public static class CreateTable {

        private final String tableName;
        private final DatabaseType databaseType;
        private final List<String> columns = new ArrayList<>();

        public CreateTable rawColumn(String definition) {
            this.columns.add(definition);
            return this;
        }

        public CreateTable column(String name, Class<?> type) {
            return column(name, type, false);
        }

        public CreateTable column(String name, Class<?> type, boolean primaryKey) {
            String sqlType = toSqlType(type);
            String definition = "`" + name + "` " + sqlType;
            if (primaryKey) definition += " PRIMARY KEY";
            this.columns.add(definition);
            return this;
        }

        public DatabaseQuery build() {
            String sql = "CREATE TABLE IF NOT EXISTS `" + this.tableName + "` (" + String.join(", ", this.columns) + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
            return new DatabaseQuery(sql, new ArrayList<>());
        }

        private String toSqlType(Class<?> type) {
            if (type == String.class) return "VARCHAR(255) NOT NULL";
            if (type == Integer.class || type == int.class) return "INT NOT NULL DEFAULT 0";
            if (type == Long.class    || type == long.class) return "BIGINT NOT NULL DEFAULT 0";
            if (type == Double.class  || type == double.class) return "DOUBLE NOT NULL DEFAULT 0";
            if (type == Boolean.class || type == boolean.class) return "TINYINT(1) NOT NULL DEFAULT 0";
            if (type == Float.class   || type == float.class) return "FLOAT NOT NULL DEFAULT 0";
            throw new IllegalArgumentException("Nieobsługiwany typ kolumny: " + type.getSimpleName());
        }
    }

    public static class Upsert {

        private final String tableName;
        private final DatabaseType databaseType;
        private final Map<String, Object> data = new LinkedHashMap<>();

        private Upsert(String tableName, DatabaseType databaseType) {
            this.tableName = tableName;
            this.databaseType = databaseType;
        }

        public Upsert set(String column, Object value) {
            this.data.put(column, value);
            return this;
        }

        public DatabaseQuery build() {
            final List<String> columns = new ArrayList<>(this.data.keySet());
            final List<Object> params = new ArrayList<>(this.data.values());
            final List<String> placeholders = new ArrayList<>();

            for (int i = 0; i < columns.size(); i++) placeholders.add("?");

            List<String> updates = new ArrayList<>();
            for (String itColumn : columns) updates.add("`" + itColumn + "` = VALUES(`" + itColumn + "`)");

            String sql = "INSERT INTO `" + this.tableName + "` (`" + String.join("`, `", columns) + "`) VALUES (" + String.join(", ", placeholders) + ") ON DUPLICATE KEY UPDATE " + String.join(", ", updates);

            return new DatabaseQuery(sql, params);
        }
    }

    public static class Update {

        private final String tableName;
        private final Map<String, Object> data = new LinkedHashMap<>();
        private String whereColumn;
        private Object whereValue;

        private Update(String tableName) { this.tableName = tableName; }

        public Update set(String column, Object value) {
            this.data.put(column, value);
            return this;
        }

        public Update where(String column, Object value) {
            this.whereColumn = column;
            this.whereValue = value;
            return this;
        }

        public DatabaseQuery build() {
            if (this.whereColumn == null) throw new IllegalStateException("UPDATE wymaga .where()");

            List<String> setClauses = new ArrayList<>();
            List<Object> params = new ArrayList<>();

            for (Map.Entry<String, Object> entry : this.data.entrySet()) {
                setClauses.add("`" + entry.getKey() + "` = ?");
                params.add(entry.getValue());
            }
            params.add(this.whereValue);

            String sql = "UPDATE `" + this.tableName + "` SET " + String.join(", ", setClauses) + " WHERE `" + this.whereColumn + "` = ?";
            return new DatabaseQuery(sql, params);
        }
    }

    public static class Select {

        private final String tableName;
        private String whereColumn;
        private Object whereValue;

        private Select(String tableName) { this.tableName = tableName; }

        public Select where(String column, Object value) {
            this.whereColumn = column;
            this.whereValue  = value;
            return this;
        }

        public DatabaseQuery build() {
            if (this.whereColumn == null) {
                return new DatabaseQuery("SELECT * FROM `" + this.tableName + "`", new ArrayList<>());
            }

            List<Object> params = new ArrayList<>();
            params.add(this.whereValue);

            String sql = "SELECT * FROM `" + this.tableName + "` WHERE `" + this.whereColumn + "` = ?";
            return new DatabaseQuery(sql, params);
        }
    }

    public static class Delete {

        private final String tableName;
        private String whereColumn;
        private Object whereValue;

        private Delete(String tableName) { this.tableName = tableName; }
        public Delete where(String column, Object value) {
            this.whereColumn = column;
            this.whereValue = value;
            return this;
        }

        public DatabaseQuery build() {
            if (this.whereColumn == null) throw new IllegalStateException("DELETE wymaga .where()");

            List<Object> params = new ArrayList<>();
            params.add(this.whereValue);

            String sql = "DELETE FROM `" + this.tableName + "` WHERE `" + this.whereColumn + "` = ?";
            return new DatabaseQuery(sql, params);
        }
    }

}
