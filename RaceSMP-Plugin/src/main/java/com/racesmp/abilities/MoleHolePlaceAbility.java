package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class MoleHolePlaceAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MoleHolePlaceAbility(RaceSMPPlugin plugin) {
        super("mole_hole_place", "Mole Hole - Place", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.DIRT);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Place Mole Hole");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to place hole",
            ChatColor.GRAY + "Max 3 holes",
            ChatColor.GRAY + "(Replaces oldest)",
            ChatColor.YELLOW + "No cooldown"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        Location holeLoc = player.getLocation();
        
        // Add hole (automatically replaces oldest if 3 exist)
        data.addMoleHole(holeLoc);
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.BLOCK, holeLoc, 30, 0.5, 0.5, 0.5, 0,
            Material.DIRT.createBlockData());
        player.playSound(holeLoc, Sound.BLOCK_GRAVEL_BREAK, 1.0f, 0.8f);
        player.playSound(holeLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.5f);
        
        int holeCount = data.getMoleHoles().size();
        player.sendMessage(ChatColor.GOLD + "🕳 Mole Hole placed! (" + holeCount + "/3)");
        player.sendMessage(ChatColor.GRAY + "Location: " + 
            holeLoc.getBlockX() + ", " + holeLoc.getBlockY() + ", " + holeLoc.getBlockZ());
    }
}
