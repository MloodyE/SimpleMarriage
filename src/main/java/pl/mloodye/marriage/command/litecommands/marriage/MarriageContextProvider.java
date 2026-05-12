package pl.mloodye.marriage.command.litecommands.marriage;

import dev.rollczi.litecommands.context.ContextProvider;
import dev.rollczi.litecommands.context.ContextResult;
import dev.rollczi.litecommands.invocation.Invocation;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mloodye.marriage.configuration.MessagesConfiguration;
import pl.mloodye.marriage.domain.Marriage;
import pl.mloodye.marriage.domain.MarriageStorage;

@RequiredArgsConstructor
public class MarriageContextProvider implements ContextProvider<CommandSender, Marriage> {

    private final MessagesConfiguration messagesConfiguration;

    private final MarriageStorage marriageStorage;

    @Override
    public ContextResult<Marriage> provide(Invocation<CommandSender> invocation) {
        if (!(invocation.sender() instanceof Player player)) {
            return ContextResult.error(this.messagesConfiguration.getConsoleIsBlocked());
        }

        final Marriage marriage = this.marriageStorage.get(player.getUniqueId());
        if (marriage != null) return ContextResult.ok(() -> marriage);

        return ContextResult.error(this.messagesConfiguration.getNotMarried());
    }

}
