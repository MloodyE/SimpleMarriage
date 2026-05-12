package pl.mloodye.marriage.shared.notification;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;
import pl.mloodye.marriage.shared.util.ColorUtils;

public class NotificationDispatcher {

    public static void sendNotification(CommandSender sender, NotificationType type, String content) {
        sendNotification(sender, type, ColorUtils.fixColors(content));
    }
    public static void sendNotification(CommandSender sender, Notification notification, PlaceholderSet placeholderSet) {
        if (placeholderSet != null) sendNotification(sender, notification.getType(), ColorUtils.fixColors(placeholderSet.prepareAndGetResult(notification.getContent())));
        else sendNotification(sender, notification.getType(), ColorUtils.fixColors(notification.getContent()));
    }

    public static void sendNotification(CommandSender sender, NotificationType type, Component preparedContent) {
        switch (type) {
            case CHAT -> sender.sendMessage(preparedContent);
            case ACTIONBAR -> sender.sendActionBar(preparedContent);
            case TITLE -> sender.showTitle(Title.title(preparedContent, Component.empty()));
            case SUBTITLE -> sender.showTitle(Title.title(Component.empty(), preparedContent));
            case TITLE_AND_SUBTITLE -> {
                final String serializedContent = ColorUtils.serializeComponent(preparedContent);
                final String[] serializedContentSeparator = serializedContent.split("<N>");

                sender.clearTitle();
                sender.showTitle(Title.title(ColorUtils.fixColors(serializedContentSeparator[0].substring(0, serializedContentSeparator[0].length() - 1)), ColorUtils.fixColors(serializedContentSeparator[1])));
            }
        }
    }

}
