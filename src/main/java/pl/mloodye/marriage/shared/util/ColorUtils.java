package pl.mloodye.marriage.shared.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {

    public static final MiniMessage miniMessage = MiniMessage.miniMessage();

    private static final Pattern legacyRegex = Pattern.compile("[§&][0-9a-fk-or]");
    private static final Pattern miniMessageRegex = Pattern.compile("<\\w+>");

    private static final Map<String, String> legacyToMiniMessage = Map.ofEntries(
            Map.entry("§0", "<black>"),
            Map.entry("§1", "<dark_blue>"),
            Map.entry("§2", "<dark_green>"),
            Map.entry("§3", "<dark_aqua>"),
            Map.entry("§4", "<dark_red>"),
            Map.entry("§5", "<dark_purple>"),
            Map.entry("§6", "<gold>"),
            Map.entry("§7", "<gray>"),
            Map.entry("§8", "<dark_gray>"),
            Map.entry("§9", "<blue>"),
            Map.entry("§a", "<green>"),
            Map.entry("§b", "<aqua>"),
            Map.entry("§c", "<red>"),
            Map.entry("§d", "<light_purple>"),
            Map.entry("§e", "<yellow>"),
            Map.entry("§f", "<white>"),
            Map.entry("§k", "<obfuscated>"),
            Map.entry("§l", "<bold>"),
            Map.entry("§m", "<strikethrough>"),
            Map.entry("§n", "<underlined>"),
            Map.entry("§o", "<italic>"),
            Map.entry("§r", "<reset>"),
            Map.entry("&0", "<black>"),
            Map.entry("&1", "<dark_blue>"),
            Map.entry("&2", "<dark_green>"),
            Map.entry("&3", "<dark_aqua>"),
            Map.entry("&4", "<dark_red>"),
            Map.entry("&5", "<dark_purple>"),
            Map.entry("&6", "<gold>"),
            Map.entry("&7", "<gray>"),
            Map.entry("&8", "<dark_gray>"),
            Map.entry("&9", "<blue>"),
            Map.entry("&a", "<green>"),
            Map.entry("&b", "<aqua>"),
            Map.entry("&c", "<red>"),
            Map.entry("&d", "<light_purple>"),
            Map.entry("&e", "<yellow>"),
            Map.entry("&f", "<white>"),
            Map.entry("&k", "<obfuscated>"),
            Map.entry("&l", "<bold>"),
            Map.entry("&m", "<strikethrough>"),
            Map.entry("&n", "<underlined>"),
            Map.entry("&o", "<italic>"),
            Map.entry("&r", "<reset>")
    );

    private static final Map<String, String> miniMessageToLegacy = Map.ofEntries(
            Map.entry("<black>", "&0"),
            Map.entry("<dark_blue>", "&1"),
            Map.entry("<dark_green>", "&2"),
            Map.entry("<dark_aqua>", "&3"),
            Map.entry("<dark_red>", "&4"),
            Map.entry("<dark_purple>", "&5"),
            Map.entry("<gold>", "&6"),
            Map.entry("<gray>", "&7"),
            Map.entry("<dark_gray>", "&8"),
            Map.entry("<blue>", "&9"),
            Map.entry("<green>", "&a"),
            Map.entry("<aqua>", "&b"),
            Map.entry("<red>", "&c"),
            Map.entry("<light_purple>", "&d"),
            Map.entry("<yellow>", "&e"),
            Map.entry("<white>", "&f"),
            Map.entry("<obfuscated>", "&k"),
            Map.entry("<bold>", "<b>"),
            Map.entry("<strikethrough>", "&m"),
            Map.entry("<underlined>", "&n"),
            Map.entry("<italic>", "&o"),
            Map.entry("<reset>", "&r"),
            Map.entry("</bold>", "")
    );

    public static Component fixColors(String string) {
        final Matcher matcher = legacyRegex.matcher(string);
        while (matcher.find()) {
            final String match = matcher.group();
            string = string.replace(match, legacyToMiniMessage.getOrDefault(match, match));
        }

        return miniMessage.deserialize(string).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
    public static List<Component> fixColors(List<String> list) {
        final List<Component> output = new ArrayList<>();
        for (String string : list) output.add(ColorUtils.fixColors(string));
        return output;
    }

    public static String serializeComponent(Component component) {
        return miniMessage.serialize(component);
    }
    public static List<String> serializeListOfComponents(List<Component> components) {
        final List<String> output = new ArrayList<>();
        for (Component component : components) output.add(serializeComponent(component));
        return output;
    }

    public static String serializeComponentToPrettyString(Component component) {
        String serializedComponent = serializeComponent(component);
        if (serializedComponent.equalsIgnoreCase("<!italic>")) return "";

        final Matcher matcher = miniMessageRegex.matcher(serializedComponent);
        while (matcher.find()) {
            final String match = matcher.group();
            serializedComponent = serializedComponent.replace(match, miniMessageToLegacy.getOrDefault(match, match));

            serializedComponent = serializedComponent.replace("<!italic>", "");
            serializedComponent = serializedComponent.replace("</bold>", "");
        }

        return serializedComponent;
    }
    public static List<String> serializeListOfComponentsToPrettyString(List<Component> components) {
        final List<String> output = new ArrayList<>();
        for (Component component : components) output.add(serializeComponentToPrettyString(component));
        return output;
    }

    public static String getRawTextFromComponent(Component component) {
        return getRawTextFromString(serializeComponent(component));
    }
    public static String getRawTextFromString(String string) {
        return miniMessage.stripTags(string);
    }

}