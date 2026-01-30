package com.racesmp.managers;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import com.racesmp.models.Skill;
import com.racesmp.races.Race;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class SkillManager {
    
    private RaceSMPPlugin plugin;
    
    public SkillManager(RaceSMPPlugin plugin) {
        this.plugin = plugin;
    }
    
    public void openSkillTree(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (!data.hasRace()) {
            player.sendMessage(ChatColor.RED + "You haven't selected a race yet!");
            return;
        }
        
        Race race = plugin.getRaceManager().getRace(data.getRaceName());
        if (race == null) return;
        
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_PURPLE + race.getName() + " Skill Tree");
        
        List<Skill> skills = race.getSkills();
        
        for (int i = 0; i < skills.size() && i < 5; i++) {
            Skill skill = skills.get(i);
            ItemStack item;
            
            boolean unlocked = data.hasSkill(skill.getId()) || skill.getLevel() == 0;
            
            if (unlocked) {
                item = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
            } else {
                item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
            }
            
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(ChatColor.GOLD + skill.getName());
            
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add(ChatColor.GRAY + skill.getDescription());
            lore.add("");
            
            if (skill.getLevel() > 0) {
                if (unlocked) {
                    lore.add(ChatColor.GREEN + "✓ UNLOCKED");
                } else {
                    lore.add(ChatColor.YELLOW + "Required Items:");
                    for (Map.Entry<Material, Integer> req : skill.getRequiredItems().entrySet()) {
                        lore.add(ChatColor.WHITE + "  • " + req.getValue() + "x " + 
                                req.getKey().name().replace("_", " "));
                    }
                    lore.add("");
                    lore.add(ChatColor.GRAY + "Click to unlock!");
                }
            } else {
                lore.add(ChatColor.AQUA + "Starting Ability");
            }
            
            meta.setLore(lore);
            item.setItemMeta(meta);
            
            inv.setItem(10 + i, item);
        }
        
        player.openInventory(inv);
    }
    
    public boolean tryUnlockSkill(Player player, Skill skill) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        // Check if already unlocked
        if (data.hasSkill(skill.getId())) {
            player.sendMessage(ChatColor.RED + "You already have this skill!");
            return false;
        }
        
        // Check previous skill unlocked (linear tree)
        Race race = plugin.getRaceManager().getRace(data.getRaceName());
        List<Skill> skills = race.getSkills();
        
        if (skill.getLevel() > 1) {
            Skill prevSkill = skills.get(skill.getLevel() - 1);
            if (!data.hasSkill(prevSkill.getId())) {
                player.sendMessage(ChatColor.RED + "You must unlock the previous skill first!");
                return false;
            }
        }
        
        // Check and consume items
        for (Map.Entry<Material, Integer> req : skill.getRequiredItems().entrySet()) {
            if (!player.getInventory().containsAtLeast(new ItemStack(req.getKey()), req.getValue())) {
                player.sendMessage(ChatColor.RED + "You don't have enough items!");
                return false;
            }
        }
        
        // Remove items
        for (Map.Entry<Material, Integer> req : skill.getRequiredItems().entrySet()) {
            player.getInventory().removeItem(new ItemStack(req.getKey(), req.getValue()));
        }
        
        // Unlock skill
        data.unlockSkill(skill.getId());
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        
        player.sendMessage(ChatColor.GREEN + "Unlocked: " + skill.getName() + "!");
        
        // Give ability item if it's an ability
        if (skill.getType() == Skill.SkillType.ABILITY) {
            plugin.getAbilityManager().giveAbilityItem(player, skill.getId());
        }
        
        return true;
    }
}
