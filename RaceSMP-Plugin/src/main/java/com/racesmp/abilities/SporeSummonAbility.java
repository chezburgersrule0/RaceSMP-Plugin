package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Bogged;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class SporeSummonAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public SporeSummonAbility(RaceSMPPlugin plugin) {
        super("spore_summon", "Spore Summon", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.BONE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_GRAY + "Spore Summon");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to summon a bogged",
            ChatColor.GRAY + "Hostile to all except you",
            ChatColor.GRAY + "Lasts 1 minute or until death",
            ChatColor.GRAY + "Can have multiple active",
            ChatColor.YELLOW + "Cost: 5 mushroom points"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMushroomPoints() < 5) {
            player.sendMessage(ChatColor.RED + "Not enough mushroom points! (Need 5)");
            return;
        }
        
        // Remove 5 mushroom points
        data.removeMushroomPoints(5);
        
        // Summon bogged
        Location spawnLoc = player.getLocation().add(player.getLocation().getDirection().multiply(2));
        org.bukkit.entity.LivingEntity bogged = (org.bukkit.entity.LivingEntity) player.getWorld().spawnEntity(spawnLoc, EntityType.BOGGED);
        
        // Make it glow green to show it's player's summon
        bogged.setGlowing(true);
        bogged.setCustomName(ChatColor.GREEN + player.getName() + "'s Spore Minion");
        bogged.setCustomNameVisible(true);
        
        // Visual effects
        player.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, spawnLoc, 30, 1, 1, 1);
        player.playSound(spawnLoc, Sound.ENTITY_ZOMBIE_VILLAGER_CONVERTED, 1.0f, 0.7f);
        
        player.sendMessage(ChatColor.DARK_GRAY + "Summoned a Spore Minion!");
        
        // Store player UUID in bogged's scoreboard tag so it doesn't attack owner
        bogged.addScoreboardTag("mycari_summon_" + player.getUniqueId().toString());
        
        // Remove after 1 minute
        new BukkitRunnable() {
            @Override
            public void run() {
                if (bogged.isValid() && !bogged.isDead()) {
                    bogged.getWorld().spawnParticle(Particle.SMOKE, bogged.getLocation(), 20, 0.5, 1, 0.5);
                    bogged.remove();
                    player.sendMessage(ChatColor.GRAY + "Your Spore Minion has expired.");
                }
            }
        }.runTaskLater(plugin, 1200); // 60 seconds = 1200 ticks
    }
}
