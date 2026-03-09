package com.github.lukoxyz.guilds.command.arguments;

import com.github.lukoxyz.guilds.GuildsConstants;
import com.github.lukoxyz.guilds.GuildsPlugin;
import com.github.lukoxyz.guilds.misc.command.CommandArgument;
import com.github.lukoxyz.guilds.misc.command.CommandContext;
import com.github.lukoxyz.guilds.model.user.User;
import com.github.lukoxyz.guilds.view.GuildView;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class MenuArgument implements CommandArgument {

    private final GuildsPlugin plugin;

    public MenuArgument(GuildsPlugin plugin) { this.plugin = plugin; }

    @Override
    public String getPermission() { return null; }

    @Override
    public String getUsage() { return "§cUtilize /guilda menu."; }

    @Override
    public int getRequiredArgs() { return 0; }

    @Override
    public void execute(CommandContext context) {

        if (context.getSender() instanceof ConsoleCommandSender) {

            context.getSender().sendMessage(GuildsConstants.CANNOT_PERFORM_FROM_CONSOLE);
            return;

        }

        Player player = context.getSenderAsPlayer();
        User user = plugin.getUserCache().get(player.getName());

        if (user == null) {

            player.sendMessage(GuildsConstants.CANNOT_FIND_USER);
            return;

        }

        if (!user.hasGuild()) {

            player.sendMessage(GuildsConstants.WITHOUT_GUILD);
            return;

        }

        plugin.getViewFrame().open(GuildView.class, context.getSenderAsPlayer());

    }

}
