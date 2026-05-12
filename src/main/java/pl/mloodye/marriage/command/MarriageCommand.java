package pl.mloodye.marriage.command;

import dev.rollczi.litecommands.annotations.argument.Arg;
import org.bukkit.plugin.java.JavaPlugin;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.configuration.PluginConfiguration;
import pl.mloodye.marriage.domain.Marriage;
import pl.mloodye.marriage.domain.MarriageRepository;
import pl.mloodye.marriage.domain.MarriageService;
import pl.mloodye.marriage.domain.MarriageStorage;
import pl.mloodye.marriage.invsee.InvSeeView;
import pl.mloodye.marriage.playerdata.PlayerData;
import pl.mloodye.marriage.playerdata.PlayerDataCache;
import pl.mloodye.marriage.playerdata.PlayerDataStorage;
import pl.mloodye.marriage.shared.notification.NotificationDispatcher;
import pl.mloodye.marriage.shared.notification.NotificationType;
import pl.mloodye.marriage.shared.placeholder.PlaceholderSet;
import pl.mloodye.marriage.shared.util.DateUtils;
import pl.mloodye.marriage.teleport.TeleportService;
import pl.mloodye.marriage.shared.util.TimeUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@RequiredArgsConstructor
@Command(name = "marriage", aliases = "marry")
public class MarriageCommand {

    private final PluginConfiguration pluginConfiguration;
    private final MessagesConfiguration messagesConfiguration;

    private final PlayerDataStorage playerDataStorage;

    private final MarriageStorage marriageStorage;
    private final MarriageService marriageService;

    private final InvSeeView invSeeView;

    private final TeleportService teleportService;

    @Execute
    public void onHelp(@Context Player player) {
        NotificationDispatcher.sendNotification(player, NotificationType.CHAT, String.join("\n", this.messagesConfiguration.getHelpInfo()));
    }

    @Execute
    public void onDefault(@Context Player player, @Arg("nick") Player targetPlayer) {
        if (player.equals(targetPlayer)) {
            this.messagesConfiguration.getCannotMarryYourself().send(player);
            return;
        }

        if (this.marriageStorage.contains(player.getUniqueId())) {
            this.messagesConfiguration.getAlreadyMarried().send(player);
            return;
        }

        if (this.marriageStorage.contains(targetPlayer.getUniqueId())) {
            this.messagesConfiguration.getTargetAlreadyMarried().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayer.getName()));
            return;
        }

        final PlayerData targetPlayerData = this.playerDataStorage.get(targetPlayer.getUniqueId());
        if (targetPlayerData.getCache().hasActiveProposalTo(player.getUniqueId())) {
            this.messagesConfiguration.getProposalAlreadyReceivedFromTarget().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayer.getName()));
            return;
        }

        final PlayerData playerData = this.playerDataStorage.get(player.getUniqueId());
        if (playerData.getCache().hasActiveProposalTo(targetPlayer.getUniqueId())) {
            this.messagesConfiguration.getProposalAlreadySent().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayer.getName()));
            return;
        }

        final PlayerDataCache playerCache = playerData.getCache();
        playerCache.addProposal(
                targetPlayer.getUniqueId(),
                Duration.ofSeconds(this.pluginConfiguration.getProposalExpirationInSeconds())
        );

        this.messagesConfiguration.getProposalSent().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayer.getName()));
        this.messagesConfiguration.getProposalReceived().send(targetPlayer, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", player.getName()));
    }

    @Execute(name = "accept")
    public void onAccept(@Context Player player, @Arg("nick") String targetPlayerName) {
        final PlayerData targetPlayerData = this.playerDataStorage.get(targetPlayerName);
        final Player targetPlayer = Bukkit.getPlayer(targetPlayerData.getUniqueId());
        if (targetPlayer == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getPlayerIsOffline().replace("{PLAYER_NAME}", targetPlayerName));
            return;
        }

        if (!targetPlayerData.getCache().hasActiveProposalTo(player.getUniqueId())) {
            this.messagesConfiguration.getNoProposalToAccept().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayerName));
            return;
        }

        targetPlayerData.getCache().removeProposal(player.getUniqueId());
        this.marriageService.create(targetPlayer.getUniqueId(), player.getUniqueId());

        this.messagesConfiguration.getMarriageCreated().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayer.getName()));
        this.messagesConfiguration.getMarriageCreated().send(targetPlayer, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", player.getName()));
    }

    @Execute(name = "deny")
    public void onDeny(@Context Player player, @Arg("nick") String targetPlayerName) {
        final PlayerData targetPlayerData = this.playerDataStorage.get(targetPlayerName);
        final Player targetPlayer = Bukkit.getPlayer(targetPlayerData.getUniqueId());
        if (targetPlayer == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getPlayerIsOffline().replace("{PLAYER_NAME}", targetPlayerName));
            return;
        }

        if (!targetPlayerData.getCache().hasActiveProposalTo(player.getUniqueId())) {
            this.messagesConfiguration.getNoProposalToDeny().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayerName));
            return;
        }

        targetPlayerData.getCache().removeProposal(player.getUniqueId());

        this.messagesConfiguration.getProposalDenied().send(targetPlayer, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", player.getName()));
        this.messagesConfiguration.getProposalDeniedSelf().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", targetPlayerName));
    }

    @Execute(name = "info")
    public void onInfo(@Context Player player) {
        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        final UUID partnerUniqueId = marriage.getPartnerOne().equals(player.getUniqueId()) ? marriage.getPartnerTwo() : marriage.getPartnerOne();

        final String partnerName = this.playerDataStorage.get(partnerUniqueId).getName();
        final String marriageDate = DateUtils.getFormattedDateAndTime(marriage.getTimeOfCreation().toEpochMilli());
        final String marriageDuration = TimeUtils.getFormattedTime(Duration.between(marriage.getTimeOfCreation(), Instant.now()), true);

        NotificationDispatcher.sendNotification(player, NotificationType.CHAT, String.join("\n", this.messagesConfiguration.getMarriageInfo())
                .replace("{PARTNER_NAME}", partnerName)
                .replace("{MARRIAGE_DATE}", marriageDuration)
                .replace("{MARRIAGE_DURATION}", marriageDate)
        );
    }

    @Execute(name = "invsee")
    public void onInvSee(@Context Player player, @Context Marriage playerMarriage) {
        final UUID partnerUniqueId = playerMarriage.getPartnerUniqueId(player.getUniqueId());
        final Player partner = Bukkit.getPlayer(partnerUniqueId);
        if (partner == null) {
            this.messagesConfiguration.getPartnerIsOffline().send(player);
            return;
        }

        player.openInventory(this.invSeeView.get(partner));
    }

    @Execute(name = "divorce")
    public void onDivorce(@Context Player player) {
        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        final PlayerData playerData = this.playerDataStorage.get(player.getUniqueId());

        if (!playerData.getCache().hasActiveDivorceConfirmation()) {
            playerData.getCache().addDivorceConfirmation(Duration.ofSeconds(this.pluginConfiguration.getDivorceConfirmationExpirationInSeconds()));
            this.messagesConfiguration.getDivorceConfirmation().send(player);
            return;
        }

        playerData.getCache().clearDivorceConfirmation();

        final UUID partnerUniqueId = marriage.getPartnerOne().equals(player.getUniqueId()) ? marriage.getPartnerTwo() : marriage.getPartnerOne();
        final String partnerName = this.playerDataStorage.get(partnerUniqueId).getName();
        final Player partner = marriage.getPartner(player);

        this.marriageService.delete(marriage);

        this.messagesConfiguration.getDivorceDone().send(player, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", partnerName));
        if (partner != null) this.messagesConfiguration.getDivorcePartnerNotified().send(partner, new PlaceholderSet().addPlaceholder("{PLAYER_NAME}", player.getName()));
    }


    @Execute(name = "tp")
    public void onTp(@Context Player player) {
        if (!this.pluginConfiguration.isTeleportpFeatureEnabled()) {
            this.messagesConfiguration.getFeatureDisabled().send(player);
            return;
        }

        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        final Player partner = marriage.getPartner(player);
        if (partner == null) {
            this.messagesConfiguration.getPartnerIsOffline().send(player);
            return;
        }

        this.teleportService.create(
                player,
                partner.getLocation(),
                this.pluginConfiguration.getTeleportCountdownInSeconds(),
                () -> this.messagesConfiguration.getTeleportDone().send(player)
        );
    }

    @Execute(name = "sethome")
    public void onSetHome(@Context Player player) {
        if (!this.pluginConfiguration.isHomeFeatureEnabled()) {
            this.messagesConfiguration.getFeatureDisabled().send(player);
            return;
        }

        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        marriage.setHomeLocation(player.getLocation());
        this.messagesConfiguration.getHomeSet().send(player);
    }

    @Execute(name = "home")
    public void onHome(@Context Player player) {
        if (!this.pluginConfiguration.isHomeFeatureEnabled()) {
            this.messagesConfiguration.getFeatureDisabled().send(player);
            return;
        }

        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage == null) {
            NotificationDispatcher.sendNotification(player, NotificationType.CHAT, this.messagesConfiguration.getNotMarried());
            return;
        }

        if (!marriage.hasHome()) {
            this.messagesConfiguration.getHomeNotSet().send(player);
            return;
        }

        this.teleportService.create(
                player,
                marriage.getHomeLocation(),
                this.pluginConfiguration.getTeleportCountdownInSeconds(),
                () -> this.messagesConfiguration.getTeleportDone().send(player)
        );
    }

    @Execute(name = "reload")
    @Permission("simple-marriage.command.reload")
    public void onReload(@Context CommandSender commandSender) {
        this.pluginConfiguration.load(true);
        this.messagesConfiguration.load(true);

        this.messagesConfiguration.getConfigurationsHasBeenReloaded().send(commandSender);
    }

}
