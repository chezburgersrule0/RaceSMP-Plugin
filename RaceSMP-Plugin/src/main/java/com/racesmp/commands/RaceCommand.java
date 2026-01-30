package com.racesmp.commands;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import com.racesmp.races.Race;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class RaceCommand implements CommandExecutor {
    
    private RaceSMPPlugin plugin;
    
    public RaceCommand(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command!");
            return true;
        }
        
        Player player = (Player) sender;
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
            if (!data.hasRace()) {
                player.sendMessage(ChatColor.RED + "You haven't selected a race yet!");
                return true;
            }
            
            Race race = plugin.getRaceManager().getRace(data.getRaceName());
            player.sendMessage(ChatColor.GOLD + "=== Your Race: " + race.getName() + " ===");
            player.sendMessage(ChatColor.GRAY + race.getDescription());
            player.sendMessage(ChatColor.YELLOW + "Unlocked Skills: " + data.getUnlockedSkills().size());
            return true;
        }
        
        // Check if selection is enabled
        if (!plugin.getRaceManager().isSelectionEnabled()) {
            player.sendMessage(ChatColor.RED + "The gem selection ceremony hasn't started yet!");
            return true;
        }
        
        // Check if player already has a race
        if (data.hasRace()) {
            player.sendMessage(ChatColor.RED + "You have already selected the " + data.getRaceName() + " race!");
            return true;
        }
        
        // Open selection GUI
        openSelectionGUI(player);
        return true;
    }
    
    private void openSelectionGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + "Select Your Race");
        
        int slot = 10;
        for (Race race : plugin.getRaceManager().getAllRaces()) {
            ItemStack gem = new ItemStack(race.getGemMaterial());
            ItemMeta meta = gem.getItemMeta();
            meta.setDisplayName(ChatColor.GOLD + race.getName());
            
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(ChatColor.GRAY + race.getDescription());
            lore.add("");
            
            int available = plugin.getRaceManager().getAvailableSlots(race.getName());
            if (available > 0) {
                lore.add(ChatColor.GREEN + "Available Slots: " + available + "/" + race.getMaxSlots());
                lore.add("");
                lore.add(ChatColor.YELLOW + "Click to select!");
            } else {
                lore.add(ChatColor.RED + "FULL - No slots available");
            }
            
            meta.setLore(lore);
            gem.setItemMeta(meta);
            
            inv.setItem(slot, gem);
            slot += 2;
        }
        
        player.openInventory(inv);
    }
}
