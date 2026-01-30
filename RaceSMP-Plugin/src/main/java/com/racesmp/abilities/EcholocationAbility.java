package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class EcholocationAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public EcholocationAbility(RaceSMPPlugin plugin) {
        super("echolocation", "Echolocation", 30);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.ECHO_SHARD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "Echolocation");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to echolocate",
            ChatColor.GRAY + "Highlight all creatures (40 blocks)",
            ChatColor.YELLOW + "Glowing for 15 seconds",
            ChatColor.BLUE + "Only works in water",
            ChatColor.YELLOW + "Cooldown: 30 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        // Check if in water
        if (!player.isInWater() && player.getLocation().getBlock().getType() != Material.WATER) {
            player.sendMessage(ChatColor.RED + "You must be in water to echolocate!");
            return;
        }
        
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendMessage(ChatColor.RED + "Cooldown: " + remaining + " seconds");
            return;
        }
        
        // Apply glowing to all living entities within 40 blocks
        int entitiesFound = 0;
        for (Entity entity : player.getNearbyEntities(40, 40, 40)) {
            if (entity instanceof LivingEntity && entity != player) {
                ((LivingEntity) entity).addPotionEffect(
                    new PotionEffect(PotionEffectType.GLOWING, 300, 0) // 15 seconds
                );
                entitiesFound++;
            }
        }
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.SONIC_BOOM, player.getLocation(), 1);
        player.getWorld().spawnParticle(Particle.BUBBLE_POP, player.getLocation(), 50, 5, 5, 5);
        player.playSound(player.getLocation(), Sound.ENTITY_DOLPHIN_AMBIENT_WATER, 2.0f, 0.5f);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_AMBIENT, 1.0f, 2.0f);
        
        player.sendMessage(ChatColor.AQUA + "🌊 Echolocation! Found " + entitiesFound + " creatures.");
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
