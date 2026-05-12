package pl.mloodye.marriage.command.litecommands;

import dev.rollczi.litecommands.handler.result.ResultHandlerChain;
import dev.rollczi.litecommands.invalidusage.InvalidUsage;
import dev.rollczi.litecommands.invocation.Invocation;
import dev.rollczi.litecommands.schematic.Schematic;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import pl.mloodye.marriage.shared.util.ColorUtils;

@RequiredArgsConstructor
public class InvalidUsageHandler implements dev.rollczi.litecommands.invalidusage.InvalidUsageHandler<CommandSender> {

    private final String usageMessage;

    @Override
    public void handle(Invocation<CommandSender> invocation, InvalidUsage<CommandSender> result, ResultHandlerChain<CommandSender> chain) {
        final Schematic schematic = result.getSchematic();
        final CommandSender sender = invocation.sender();
        if (schematic.isOnlyFirst()) {
            sender.sendMessage(ColorUtils.fixColors(this.usageMessage.replace("{USAGE}", schematic.first())));
            return;
        }

        String usageColor = this.usageMessage.replace("{USAGE}", "");
        usageColor = usageColor.substring(usageColor.length() - 2);

        sender.sendMessage(ColorUtils.fixColors(this.usageMessage.replace("{USAGE}", "")));
        for (String scheme : schematic.all()) {
            sender.sendMessage(ColorUtils.fixColors(" &8- " + usageColor + scheme));
        }
    }

}
