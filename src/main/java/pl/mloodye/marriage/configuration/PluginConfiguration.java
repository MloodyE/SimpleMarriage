package pl.mloodye.marriage.configuration;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import lombok.Getter;
import pl.mloodye.marriage.database.DatabaseType;

@Getter
public class PluginConfiguration extends OkaeriConfig {

    @Comment("# Available types of databases: MYSQL, H2")
    private DatabaseType databaseType = DatabaseType.H2;

    @Comment("")
    @Comment("# Settings ignored when databaseType is H2")
    private String databaseHost = "localhost";
    private int databasePort = 3306;
    private String databaseUser = "";
    private String databasePassword = "";
    private String databaseBase = "main";

    @Comment("")
    private long proposalExpirationInSeconds = 60, divorceConfirmationExpirationInSeconds = 60;

    @Comment("")
    @Comment("# Maximum distance (in blocks) between partners to use /kiss and /hug")
    private double interactionMaxDistance = 3.0;

    @Comment("")
    @Comment("# Teleport countdown in seconds before /marry tp and /marry home execute")
    private int teleportCountdownInSeconds = 3;

    @Comment("")
    private boolean teleportpFeatureEnabled = true, homeFeatureEnabled = true;


}
