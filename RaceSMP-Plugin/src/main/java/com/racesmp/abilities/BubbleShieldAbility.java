package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;

public class BubbleShieldAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public BubbleShieldAbility(RaceSMPPlugin plugin) {
        super("bubble_shield", "Bubble Shield", 30);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.TURTLE_HELMET);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "Bubble Shield");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to activate shield",
            ChatColor.GRAY + "Deflects 10 projectiles",
            ChatColor.GRAY + "Lasts 1 minute",
            ChatColor.GRAY + "Prevents fire (not lava)",
            ChatColor.YELLOW + "Uses water bucket if on land",
            ChatColor.YELLOW + "Cooldown: 30 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.hasBubbleShield()) {
            player.sendMessage(ChatColor.RED + "Bubble Shield already active!");
            return;
        }
        
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendMessage(ChatColor.RED + "Cooldown: " + remaining + " seconds");
            return;
        }
        
        boolean inWater = player.isInWater() || player.getLocation().getBlock().getType() == Material.WATER;
        
        // If not in water, consume water bucket
        if (!inWater) {
            ItemStack waterBucket = new ItemStack(Material.WATER_BUCKET);
            if (!player.getInventory().containsAtLeast(waterBucket, 1)) {
                player.sendMessage(ChatColor.RED + "Need a water bucket to activate on land!");
                return;
            }
            player.getInventory().removeItem(waterBucket);
            player.sendMessage(ChatColor.GRAY + "Consumed water bucket.");
        }
        
        // Activate shield
        data.setBubbleShieldProjectiles(0);
        data.setBubbleShieldEndTime(System.currentTimeMillis() + 60000); // 1 minute
        
        player.sendMessage(ChatColor.BLUE + "🛡 BUBBLE SHIELD ACTIVATED!");
        player.playSound(player.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.0f, 1.0f);
        player.getWorld().spawnParticle(Particle.BUBBLE_POP, player.getLocation(), 50, 1, 1, 1);
        
        // Visual shield effect (runs for 1 minute or until 10 projectiles)
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (!player.isOnline() || !data.hasBubbleShield()) {
                    if (player.isOnline()) {
                        player.sendMessage(ChatColor.GRAY + "Bubble Shield dissipated.");
                        player.playSound(player.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 0.5f, 1.0f);
                    }
                    cancel();
                    return;
                }
                
                // Sphere of bubble particles
                if (ticks % 5 == 0) {
                    for (int i = 0; i < 20; i++) {
                        double angle = (i / 20.0) * Math.PI * 2;
                        double x = Math.cos(angle) * 1.5;
                        double z = Math.sin(angle) * 1.5;
                        Location particleLoc = player.getLocation().add(x, 1, z);
                        player.getWorld().spawnParticle(Particle.BUBBLE, particleLoc, 1, 0, 0, 0, 0);
                    }
                }
                
                // Put out fire
                if (player.getFireTicks() > 0) {
                    player.setFireTicks(0);
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
}
