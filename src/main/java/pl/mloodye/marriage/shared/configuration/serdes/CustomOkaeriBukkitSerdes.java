package pl.mloodye.marriage.shared.configuration.serdes;

import eu.okaeri.configs.serdes.OkaeriSerdesPack;
import eu.okaeri.configs.serdes.SerdesRegistry;
import lombok.NonNull;
import pl.mloodye.marriage.shared.configuration.serdes.serializers.*;
import pl.mloodye.marriage.shared.configuration.serdes.transformers.*;

public class CustomOkaeriBukkitSerdes implements OkaeriSerdesPack {

    @Override
    public void register(@NonNull SerdesRegistry registry) {
        registry.register(new LocationSerializer());
        registry.register(new PotionEffectSerializer());
        registry.register(new ItemStackSerializer());
        registry.register(new ItemMetaSerializer());

        registry.register(new StringEnchantmentTransformer());
        registry.register(new StringPotionEffectTypeTransformer());
        whenClass("org.bukkit.Tag", () -> registry.register(new StringTagTransformer()));
        registry.register(new StringWorldTransformer());
    }

    private static void whenClass(@NonNull String name, @NonNull Runnable runnable) {
        try {
            Class.forName(name);
            runnable.run();
        } catch (ClassNotFoundException ignored) {
        }
    }

}