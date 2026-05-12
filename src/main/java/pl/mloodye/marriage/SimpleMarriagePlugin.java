package pl.mloodye.marriage;

import dev.rollczi.litecommands.bukkit.LiteBukkitFactory;
import dev.rollczi.litecommands.bukkit.LiteBukkitMessages;
import lombok.Getter;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import pl.mloodye.marriage.command.GiftCommand;
import pl.mloodye.marriage.command.HugCommand;
import pl.mloodye.marriage.command.KissCommand;
import pl.mloodye.marriage.command.litecommands.InvalidUsageHandler;
import pl.mloodye.marriage.command.MarriageCommand;
import pl.mloodye.marriage.command.litecommands.marriage.MarriageContextProvider;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.configuration.PluginConfiguration;
import pl.mloodye.marriage.configuration.view.InvSeeViewConfiguration;
import pl.mloodye.marriage.database.Database;
import pl.mloodye.marriage.database.DatabaseQueue;
import pl.mloodye.marriage.database.DatabaseType;
import pl.mloodye.marriage.domain.*;
import pl.mloodye.marriage.invsee.InvSeeView;
import pl.mloodye.marriage.playerdata.PlayerDataListener;
import pl.mloodye.marriage.playerdata.PlayerDataRepository;
import pl.mloodye.marriage.playerdata.PlayerDataService;
import pl.mloodye.marriage.playerdata.PlayerDataStorage;
import pl.mloodye.marriage.shared.configuration.ConfigurationHelper;
import pl.mloodye.marriage.shared.logger.FastLogger;
import pl.mloodye.marriage.shared.task.TaskDispatcher;
import pl.mloodye.marriage.teleport.TeleportService;

import java.util.concurrent.TimeUnit;

@Getter
public class SimpleMarriagePlugin extends JavaPlugin {

    private Metrics metrics;

    private PluginConfiguration pluginConfiguration;
    private MessagesConfiguration messagesConfiguration;
    private InvSeeViewConfiguration invSeeViewConfiguration;

    private Database database;
    private DatabaseQueue databaseQueue;

    private PlayerDataStorage playerDataStorage;
    private PlayerDataRepository playerDataRepository;
    private PlayerDataService playerDataService;

    private MarriageStorage marriageStorage;
    private MarriageRepository marriageRepository;
    private MarriageService marriageService;

    private InvSeeView invSeeView;

    private TeleportService teleportService;


    @Override
    public void onEnable() {
        FastLogger.assignLogger(this.getLogger());

        this.metrics = new Metrics(this, 31209);

        this.pluginConfiguration = ConfigurationHelper.prepareConfiguration(PluginConfiguration.class, this.getDataFolder(), "pluginConfiguration");
        this.messagesConfiguration = ConfigurationHelper.prepareConfiguration(MessagesConfiguration.class, this.getDataFolder(), "messagesConfiguration");
        this.invSeeViewConfiguration = ConfigurationHelper.prepareConfiguration(InvSeeViewConfiguration.class, this.getDataFolder(), "invseeViewConfiguration");

        this.database = new Database();
        this.databaseQueue = new DatabaseQueue(this.database);
        this.initializeDatabase();

        this.playerDataStorage = new PlayerDataStorage();
        this.playerDataRepository = new PlayerDataRepository(this.database, this.databaseQueue, this.playerDataStorage);
        this.playerDataService = new PlayerDataService(this.playerDataStorage, this.playerDataRepository);

        this.marriageStorage = new MarriageStorage();
        this.marriageRepository = new MarriageRepository(this.database, this.databaseQueue, this.marriageStorage);
        this.marriageService = new MarriageService(this.marriageStorage, this.marriageRepository);

        this.invSeeView = new InvSeeView(this);

        this.teleportService = new TeleportService(this, this.messagesConfiguration);

        final PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new PlayerDataListener(this.playerDataStorage, this.playerDataRepository, this.playerDataService), this);
        pluginManager.registerEvents(new MarriageListener(this.pluginConfiguration, this.messagesConfiguration, this.marriageStorage), this);

        this.registerCommands(
                new MarriageCommand(this.pluginConfiguration, this.messagesConfiguration, this.playerDataStorage, this.marriageStorage, this.marriageService, this.invSeeView, this.teleportService),
                new KissCommand(this.pluginConfiguration, this.messagesConfiguration, this.marriageStorage),
                new HugCommand(this.pluginConfiguration, this.messagesConfiguration, this.marriageStorage),
                new GiftCommand(this.pluginConfiguration, this.messagesConfiguration, this.marriageStorage)
        );

        this.printStartupMessage();
    }

    @Override
    public void onDisable() {
        if (this.database != null && this.database.isConnected()) {
            this.playerDataStorage.getPlayerDataMap().values().forEach(itPlayerData -> this.playerDataRepository.save(itPlayerData, true));
            this.marriageStorage.getMarriageMap().values().forEach(itMarriage -> this.marriageRepository.save(itMarriage, true));

            this.databaseQueue.flush();
            this.database.disconnect();
        }
    }

    private void initializeDatabase() {
        if (this.pluginConfiguration.getDatabaseType() == DatabaseType.H2) this.database.connectH2(this.getDataFolder());
        else this.database.connectMySQL(
                this.pluginConfiguration.getDatabaseHost(), this.pluginConfiguration.getDatabasePort(), this.pluginConfiguration.getDatabaseBase(),
                this.pluginConfiguration.getDatabaseUser(), this.pluginConfiguration.getDatabasePassword()
        );

        if (!this.database.isConnected()) {
            FastLogger.error("[Database] Nie można połączyć się z bazą danych!");
            FastLogger.error("[Database] Sprawdź konfigurację i upewnij się, że baza danych jest dostępna.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        TaskDispatcher.scheduleTaskTimer(this, true, 0, 1, TimeUnit.MINUTES, () -> this.databaseQueue.flush());
    }

    private void registerCommands(Object... commands) {
        LiteBukkitFactory.builder(this)
                .settings(settings -> settings.nativePermissions(false))
                .message(LiteBukkitMessages.PLAYER_ONLY, this.messagesConfiguration.getConsoleIsBlocked())
                .message(LiteBukkitMessages.MISSING_PERMISSIONS, this.messagesConfiguration.getNoPermission())
                .message(LiteBukkitMessages.PLAYER_NOT_FOUND, this.messagesConfiguration.getPlayerIsOffline())
                .invalidUsage(new InvalidUsageHandler(this.messagesConfiguration.getUsage()))
                .context(Marriage.class, new MarriageContextProvider(this.messagesConfiguration, this.marriageStorage))
                .commands(commands)
                .build();
    }

    private void printStartupMessage() {
        FastLogger.info("");
        FastLogger.info("  ███████╗██╗███╗   ███╗██████╗ ██╗     ███████╗");
        FastLogger.info("  ██╔════╝██║████╗ ████║██╔══██╗██║     ██╔════╝");
        FastLogger.info("  ███████╗██║██╔████╔██║██████╔╝██║     █████╗  ");
        FastLogger.info("  ╚════██║██║██║╚██╔╝██║██╔═══╝ ██║     ██╔══╝  ");
        FastLogger.info("  ███████║██║██║ ╚═╝ ██║██║     ███████╗███████╗");
        FastLogger.info("  ╚══════╝╚═╝╚═╝     ╚═╝╚═╝     ╚══════╝╚══════╝");
        FastLogger.info("  ███╗   ███╗ █████╗ ██████╗ ██████╗ ██╗ █████╗  ██████╗ ███████╗");
        FastLogger.info("  ████╗ ████║██╔══██╗██╔══██╗██╔══██╗██║██╔══██╗██╔════╝ ██╔════╝");
        FastLogger.info("  ██╔████╔██║███████║██████╔╝██████╔╝██║███████║██║  ███╗█████╗  ");
        FastLogger.info("  ██║╚██╔╝██║██╔══██║██╔══██╗██╔══██╗██║██╔══██║██║   ██║██╔══╝  ");
        FastLogger.info("  ██║ ╚═╝ ██║██║  ██║██║  ██║██║  ██║██║██║  ██║╚██████╔╝███████╗");
        FastLogger.info("  ╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝╚═╝  ╚═╝ ╚═════╝ ╚══════╝");
        FastLogger.info("");
        FastLogger.info("  ❤  Author:  " + "MloodyE");
        FastLogger.info("  ❤  Version: " + "1.0");
        FastLogger.info("  ❤  Thank you for using SimpleMarriage!");
        FastLogger.info("");
    }

}
