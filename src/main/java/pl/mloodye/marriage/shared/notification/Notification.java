package pl.mloodye.marriage.shared.notification;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.command.CommandSender;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;

@Getter @AllArgsConstructor
public class Notification {

    private NotificationType type;
    private String content;

    public void send(CommandSender commandSender)  {
        send(commandSender, null);
    }
    public void send(CommandSender commandSender, PlaceholderSet placeholderSet)  {
        if (placeholderSet == null) {
            NotificationDispatcher.sendNotification(commandSender, this.type, this.content);
            return;
        }

        final String preparedContent = placeholderSet.prepareAndGetResult(this.content);
        NotificationDispatcher.sendNotification(commandSender, this.type, preparedContent);
    }

}
