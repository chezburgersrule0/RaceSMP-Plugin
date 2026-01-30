package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class MoleHoleTeleportAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MoleHoleTeleportAbility(RaceSMPPlugin plugin) {
        super("mole_hole_teleport", "Mole Hole - Teleport", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.ENDER_PEARL);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Teleport to Mole Hole");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to open menu",
            ChatColor.GRAY + "Choose hole to teleport to",
            ChatColor.YELLOW + "No cooldown"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        List<Location> holes = data.getMoleHoles();
        
        if (holes.isEmpty()) {
            player.sendMessage(ChatColor.RED + "No mole holes placed!");
            return;
        }
        
        // Create GUI
        org.bukkit.inventory.Inventory gui = Bukkit.createInventory(null, 9, 
            ChatColor.GOLD + "Mole Holes");
        
        // Add hole items
        for (int i = 0; i < holes.size(); i++) {
            Location hole = holes.get(i);
            ItemStack holeItem = new ItemStack(Material.GRASS_BLOCK);
            ItemMeta meta = holeItem.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "Hole #" + (i + 1));
            meta.setLore(Arrays.asList(
                ChatColor.GRAY + "X: " + hole.getBlockX(),
                ChatColor.GRAY + "Y: " + hole.getBlockY(),
                ChatColor.GRAY + "Z: " + hole.getBlockZ(),
                ChatColor.YELLOW + "Click to teleport!"
            ));
            holeItem.setItemMeta(meta);
            gui.setItem(i, holeItem);
        }
        
        // Open GUI
        player.openInventory(gui);
    }
    
    public void teleportToHole(Player player, int holeIndex) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        List<Location> holes = data.getMoleHoles();
        
        if (holeIndex < 0 || holeIndex >= holes.size()) {
            return;
        }
        
        Location holeLoc = holes.get(holeIndex);
        
        // Teleport
        player.teleport(holeLoc);
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 50, 0.5, 1, 0.5);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        
        player.sendMessage(ChatColor.AQUA + "Teleported to Hole #" + (holeIndex + 1));
        player.closeInventory();
    }
}
