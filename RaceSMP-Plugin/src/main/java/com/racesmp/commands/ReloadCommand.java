package com.racesmp.commands;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements CommandExecutor {
    
    private RaceSMPPlugin plugin;
    
    public ReloadCommand(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("racesmp.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }
        
        plugin.reloadConfig();
        plugin.getDataManager().loadAllPlayers();
        sender.sendMessage(ChatColor.GREEN + "Race SMP configuration reloaded!");
        return true;
    }
}
