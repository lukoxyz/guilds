package com.github.lukoxyz.guilds.misc.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@AllArgsConstructor(staticName = "of")

@Getter

public class CommandContext {

    private final String label;
    private final CommandSender sender;
    private final String[] arguments;
    private final CustomCommand customCommand;

    public String getAsString(int argument) { return arguments[argument]; }

    public Player getSenderAsPlayer() { return (Player) sender; }

}
