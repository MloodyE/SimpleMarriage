package pl.mloodye.marriage.shared.configuration;

import eu.okaeri.configs.ConfigManager;
import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.yaml.bukkit.YamlBukkitConfigurer;
import pl.mloodye.marriage.shared.configuration.serdes.CustomOkaeriBukkitSerdes;
import pl.mloodye.marriage.shared.notification.NotificationSerializer;

import java.io.File;

public class ConfigurationHelper {

    public static <T extends OkaeriConfig> T prepareConfiguration(Class<T> clazz, File dataFolder, String pathAndConfigurationName) {
        return ConfigManager.create(clazz, (it) -> {
            it.withBindFile(dataFolder + "/configurations/" + pathAndConfigurationName + ".yml");
            it.withConfigurer(new YamlBukkitConfigurer(), new CustomOkaeriBukkitSerdes());
            it.withSerdesPack(registry -> {
                registry.register(new NotificationSerializer());
            });
            it.withRemoveOrphans(true);
            it.saveDefaults();
            it.load(true);
        });
    }

}
