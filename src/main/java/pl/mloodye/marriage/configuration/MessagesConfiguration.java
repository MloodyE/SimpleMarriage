package pl.mloodye.marriage.configuration;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import lombok.Getter;
import pl.mloodye.marriage.shared.notification.Notification;
import pl.mloodye.marriage.shared.notification.NotificationType;

import java.util.List;

@Getter
public class MessagesConfiguration extends OkaeriConfig {

    private String consoleIsBlocked = "<color:#FF0025>✖ &fThis command is blocked for console!";
    private String noPermission = "<color:#FF0025>✖ &fYou don't have permissions to this!";
    private String playerIsOffline = "<color:#FF0025>✖ &fPlayer <color:#FF0025>{PLAYER_NAME} &fis offline!";
    private String playerNotFound = "<color:#FF0025>✖ &fPlayer <color:#FF0025>{PLAYER_NAME} &fnot found!";
    private String notMarried = "<color:#FF0025>✖ &fYou are not married!";
    private String usage = "<color:#FFF200>★ &fUsage: <color:#FFF200>{USAGE}";

    @Comment("")
    private Notification cannotMarryYourself = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou cannot propose to yourself!");
    private Notification alreadyMarried = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou are already married!");
    private Notification targetAlreadyMarried = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fPlayer <color:#FF0025>{PLAYER_NAME} &fis already married!");
    private Notification proposalAlreadySent = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou have already sent a proposal to <color:#FF0025>{PLAYER_NAME}&f!");
    private Notification proposalAlreadyReceivedFromTarget = new Notification(NotificationType.CHAT, "<color:#FF0025>✖fd &fPlayer <color:#FF0025>{PLAYER_NAME} &falready sent you a proposal!\n<color:#FFF200>★ &fUse <color:#FFF200>/marry accept {PLAYER_NAME}&f.");
    @Comment("")
    private Notification proposalSent = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou have sent a marriage proposal to <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification proposalReceived = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fPlayer <color:#FFF200>{PLAYER_NAME} &fhas proposed to you!\n<color:#FFF200>★ &fUse <color:#FFF200>/marriage accept {PLAYER_NAME} &fto accept.");

    @Comment("")
    private Notification noProposalToAccept = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou don't have a proposal from <color:#FF0025>{PLAYER_NAME}&f!");
    private Notification noProposalToDeny = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou don't have a proposal from <color:#FF0025>{PLAYER_NAME}&f!");

    @Comment("")
    private Notification marriageCreated = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou are now <color:#0AFF00>married &fwith <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification proposalDenied = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fPlayer <color:#FF0025>{PLAYER_NAME} &fhas denied your proposal!");
    private Notification proposalDeniedSelf = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou have denied the proposal from <color:#FF0025>{PLAYER_NAME}&f!");

    @Comment("")
    private Notification divorceConfirmation = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fAre you sure you want to divorce? Run <color:#FFF200>/marry divorce &fagain to confirm.");
    private Notification divorceDone = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou have divorced <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification divorcePartnerNotified = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fPartner <color:#FFF200>{PLAYER_NAME} &fhas divorced you.");

    @Comment("")
    private List<String> helpInfo = List.of(
            "<color:#e563ff>❤ &8&m----------&8[&r &fMarriage Help &8]&m----------&r",
            "<color:#e563ff>❤ &8| &f/marry <nick> &8- &fSend a marriage proposal",
            "<color:#e563ff>❤ &8| &f/marry accept <nick> &8- &fAccept a proposal",
            "<color:#e563ff>❤ &8| &f/marry deny <nick> &8- &fDeny a proposal",
            "<color:#e563ff>❤ &8| &f/marry divorce &8- &fDivorce your partner",
            "<color:#e563ff>❤ &8| &f/marry info &8- &fView marriage info",
            "<color:#e563ff>❤ &8| &f/marry tp &8- &fTeleport to your partner",
            "<color:#e563ff>❤ &8| &f/marry home &8- &fTeleport to marriage home",
            "<color:#e563ff>❤ &8| &f/marry sethome &8- &fSet marriage home",
            "<color:#e563ff>❤ &8| &f/marry invsee &8- &fView partner's inventory",
            "<color:#e563ff>❤ &8&m----------&8[&r &fMarriage Help &8]&m----------&r"
    );

    @Comment("")
    private List<String> marriageInfo = List.of(
            "<color:#e563ff>❤ &8&m----------&8[&r &fMarriage Info &8]&m----------&r",
            "<color:#e563ff>❤ &8| &fPartner: <color:#e563ff>{PARTNER_NAME}",
            "<color:#e563ff>❤ &8| &fMarried since: <color:#e563ff>{MARRIAGE_DATE}",
            "<color:#e563ff>❤ &8| &fDuration: <color:#e563ff>{MARRIAGE_DURATION}",
            "<color:#e563ff>❤ &8&m----------&8[&r &fMarriage Info &8]&m----------"
    );

    @Comment("")
    private Notification partnerIsOffline = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYour partner is currently Offline!");
    private Notification partnerIsTooFarAway = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYour partner is too far away!");

    @Comment("")
    private Notification kissSent = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou kissed <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification kissReceived = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fPartner <color:#FFF200>{PLAYER_NAME} &fkissed you.");

    @Comment("")
    private Notification hugSent = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou hugged <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification hugReceived = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fPartner <color:#FFF200>{PLAYER_NAME} &fhugged you.");

    @Comment("")
    private Notification giftNoItemInHand = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYou need to hold an item in your hand!");
    private Notification giftPartnerInventoryFull = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fPartner's inventory is full!");
    private Notification giftSent = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fYou gifted <color:#0AFF00>{ITEM} &fto <color:#0AFF00>{PLAYER_NAME}&f.");
    private Notification giftReceived = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fPartner <color:#FFF200>{PLAYER_NAME} &fgifted you <color:#FFF200>{ITEM}&f.");

    @Comment("")
    private Notification teleportCountdown = new Notification(NotificationType.CHAT, "<color:#FFF200>★ &fTeleporting in <color:#FFF200>{SECONDS}s&f. &cDon't move!");
    private Notification teleportCancelled = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fTeleport cancelled - you moved!");
    private Notification teleportDone = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fTeleported successfully.");
    private Notification homeNotSet = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fYour marriage home is not set!");
    private Notification homeSet = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fMarriage home has been set!");

    @Comment("")
    private Notification featureDisabled = new Notification(NotificationType.CHAT, "<color:#FF0025>✖ &fThis feature is currently disabled!");

    @Comment("")
    private Notification configurationsHasBeenReloaded = new Notification(NotificationType.CHAT, "<color:#0AFF00>✔ &fConfigurations has been <color:#0AFF00>reloaded&f.");

    @Comment("")
    private JoinLeaveSection joinLeaveSection = new JoinLeaveSection();
    @Getter public class JoinLeaveSection extends OkaeriConfig {
        private boolean enabled = true;

        @Comment("")
        private Notification whenPartnerJoined = new Notification(NotificationType.CHAT, "<color:#e563ff>❤ &fYour partner <color:#FF0025>{PLAYER_NAME} &fjust <color:#e563ff>joined &fto the server.");
        private Notification whenPartnerLeaved = new Notification(NotificationType.CHAT, "<color:#e563ff>❤ &fYour partner <color:#FF0025>{PLAYER_NAME} &fjust <color:#e563ff>leaved &ffrom the server.");
    }

}
