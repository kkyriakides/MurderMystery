package dev.chlats.murdermystery.commands;

import org.bukkit.command.CommandSender;

public interface SubCommand<T extends CommandSender> {
    void execute(T commandSender, String[] args);
}
