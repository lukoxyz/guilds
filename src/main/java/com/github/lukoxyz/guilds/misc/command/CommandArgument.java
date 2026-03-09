package com.github.lukoxyz.guilds.misc.command;

public interface CommandArgument {

    String getPermission();

    String getUsage();

    int getRequiredArgs();

    void execute(CommandContext context);

}
