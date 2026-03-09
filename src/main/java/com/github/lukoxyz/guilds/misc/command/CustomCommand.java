package com.github.lukoxyz.guilds.misc.command;

import com.github.lukoxyz.guilds.GuildsPlugin;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;

import java.util.Arrays;
import java.util.Map;

public abstract class CustomCommand extends Command {

    private final String permission;
    private final String noPermissionMessage;

    private Map<String, CommandArgument> childCommandMap;

    public CustomCommand(String name, String description, String usage, String permission, String noPermissionMessage, String... aliases) {

        super(name, description, usage, aliases == null ? Lists.newArrayListWithCapacity(0) : Arrays.asList(aliases));

        this.permission = permission;
        this.noPermissionMessage = noPermissionMessage;

        CraftServer craftServer = (CraftServer) Bukkit.getServer();
        SimpleCommandMap simpleCommandMap = craftServer.getCommandMap();

        simpleCommandMap.register(GuildsPlugin.getInstance().getDescription().getName(), this);

    }

    protected void executeEmpty(CommandContext context) { context.getSender().sendMessage(usageMessage); }

    public final void withArgument(String string, CommandArgument commandArgument) {

        if (childCommandMap == null) childCommandMap = Maps.newHashMap();

        childCommandMap.put(string, commandArgument);

    }

    @Override
    public final boolean execute(CommandSender commandSender, String label, String[] arguments) {

        if (permission != null && !permission.isEmpty() && !commandSender.hasPermission(permission)) {

            commandSender.sendMessage("§cVocê não possui acesso a este comando.");
            return false;

        }

        if (arguments.length == 0) {

            executeEmpty(CommandContext.of(label, commandSender, arguments, this));
            return true;

        }

        CommandArgument commandArgument = childCommandMap == null ? null : childCommandMap.get(arguments[0].toLowerCase());

        if (commandArgument == null) {

            commandSender.sendMessage(getUsage());
            return false;

        }

        if (commandArgument.getPermission() != null
                && !commandArgument.getPermission().isEmpty() && !commandSender.hasPermission(commandArgument.getPermission())) {

            commandSender.sendMessage(noPermissionMessage);
            return false;

        }

        arguments = Arrays.copyOfRange(arguments, 1, arguments.length);

        if (arguments.length < commandArgument.getRequiredArgs()) {

            commandSender.sendMessage(commandArgument.getUsage());
            return false;

        }

        commandArgument.execute(CommandContext.of(label, commandSender, arguments, this));
        return true;

    }

}
