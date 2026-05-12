package pl.mloodye.marriage.shared.notification;

import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import lombok.NonNull;

public class NotificationSerializer implements ObjectSerializer<Notification> {

    @Override
    public boolean supports(@NonNull Class<? super Notification> type) {
        return Notification.class.isAssignableFrom(type);
    }

    @Override
    public void serialize(@NonNull Notification notification, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        data.add("notificationType", notification.getType(), NotificationType.class);
        data.add("notificationContent", notification.getContent(), String.class);
    }

    @Override
    public Notification deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        final NotificationType notificationType = data.get("notificationType", NotificationType.class);
        final String notificationContent = data.get("notificationContent", String.class);

        return new Notification(notificationType, notificationContent);
    }
}
