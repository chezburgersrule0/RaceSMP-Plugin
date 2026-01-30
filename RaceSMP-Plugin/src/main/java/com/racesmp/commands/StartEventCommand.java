package com.racesmp.commands;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StartEventCommand implements CommandExecutor {
    
    private RaceSMPPlugin plugin;
    
    public StartEventCommand(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("racesmp.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }
        
        plugin.getRaceManager().enableSelection();
        
        // Announce to all players
        Bukkit.broadcastMessage("");
        Bukkit.broadcastMessage(ChatColor.GOLD + "════════════════════════════════");
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "  The Race Selection Ceremony");
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "       Has Begun!");
        Bukkit.broadcastMessage("");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "  Use " + ChatColor.WHITE + "/race" + ChatColor.YELLOW + " to select your gem!");
        Bukkit.broadcastMessage(ChatColor.GOLD + "════════════════════════════════");
        Bukkit.broadcastMessage("");
        
        return true;
    }
}
