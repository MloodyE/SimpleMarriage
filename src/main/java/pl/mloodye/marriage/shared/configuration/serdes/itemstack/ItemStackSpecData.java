package pl.mloodye.marriage.shared.configuration.serdes.itemstack;

import eu.okaeri.configs.serdes.SerdesContextAttachment;
import lombok.Value;

@Value(staticConstructor = "of")
public class ItemStackSpecData implements SerdesContextAttachment {
    private final ItemStackFormat format;
}