package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MoleDrillAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public MoleDrillAbility(RaceSMPPlugin plugin) {
        super("mole_drill", "Mole Drill", 20);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_GRAY + "Mole Drill");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to activate drill",
            ChatColor.GRAY + "Instant mine 3x3 tunnel",
            ChatColor.GRAY + "Lasts 5 seconds",
            ChatColor.RED + "Hit entity = stops drill",
            ChatColor.YELLOW + "Cooldown: 20 seconds"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        if (plugin.getAbilityManager().isOnCooldown(player, getId())) {
            long remaining = plugin.getAbilityManager().getRemainingCooldown(player, getId());
            player.sendMessage(ChatColor.RED + "Cooldown: " + remaining + " seconds");
            return;
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.setMoleDrillActive(true);
        
        player.sendMessage(ChatColor.DARK_GRAY + "⛏ MOLE DRILL ACTIVATED!");
        player.playSound(player.getLocation(), Sound.BLOCK_PISTON_EXTEND, 1.0f, 0.5f);
        
        // Drill for 5 seconds
        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 100; // 5 seconds
            
            @Override
            public void run() {
                if (!player.isOnline() || !data.isMoleDrillActive() || ticks >= duration) {
                    data.setMoleDrillActive(false);
                    if (player.isOnline()) {
                        player.sendMessage(ChatColor.GRAY + "Mole Drill deactivated.");
                    }
                    cancel();
                    return;
                }
                
                // Mine 3x3 tunnel in look direction
                drillTunnel(player, data);
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
        
        // Set cooldown
        plugin.getAbilityManager().setCooldown(player, getId(), getCooldown());
    }
    
    private void drillTunnel(Player player, PlayerData data) {
        Vector direction = player.getLocation().getDirection().normalize();
        Location playerLoc = player.getLocation();
        
        // Get 3x3 grid of blocks in front of player
        Set<Block> blocksToMine = get3x3BlocksAhead(player);
        
        for (Block block : blocksToMine) {
            // Skip bedrock
            if (block.getType() == Material.BEDROCK) {
                continue;
            }
            
            // Skip air
            if (block.getType().isAir()) {
                continue;
            }
            
            // Instant mine
            block.setType(Material.AIR);
            
            // Visual effect
            block.getWorld().spawnParticle(Particle.BLOCK, block.getLocation().add(0.5, 0.5, 0.5), 
                5, 0.2, 0.2, 0.2, 0, block.getType().createBlockData());
        }
        
        // Check for entity collision
        for (Entity entity : player.getNearbyEntities(2, 2, 2)) {
            if (entity instanceof LivingEntity && entity != player) {
                Vector toEntity = entity.getLocation().subtract(playerLoc).toVector().normalize();
                
                // Check if entity is in front of player
                if (direction.dot(toEntity) > 0.7) {
                    // Hit entity!
                    ((LivingEntity) entity).damage(4.0); // 2 hearts
                    entity.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 20, 0.5, 0.5, 0.5);
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
                    
                    // Stop drill
                    data.setMoleDrillActive(false);
                    player.sendMessage(ChatColor.RED + "Drill stopped! Hit entity.");
                    return;
                }
            }
        }
        
        // Drilling sound and particles
        if (Math.random() < 0.2) {
            player.playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 0.5f, 0.8f);
            player.getWorld().spawnParticle(Particle.SMOKE, playerLoc.clone().add(direction), 5, 0.2, 0.2, 0.2, 0.05);
        }
    }
    
    private Set<Block> get3x3BlocksAhead(Player player) {
        Set<Block> blocks = new HashSet<>();
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Get perpendicular vectors for 3x3 grid
        Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
        Vector up = right.clone().crossProduct(direction).normalize();
        
        // Mine blocks 1-2 blocks ahead
        for (double dist = 1.0; dist <= 2.0; dist += 0.5) {
            Location center = eyeLoc.clone().add(direction.clone().multiply(dist));
            
            // 3x3 grid
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    // Skip the block directly below player (don't mine floor)
                    if (y == -1 && dist < 1.5) continue;
                    
                    Location blockLoc = center.clone()
                        .add(right.clone().multiply(x))
                        .add(up.clone().multiply(y));
                    blocks.add(blockLoc.getBlock());
                }
            }
        }
        
        return blocks;
    }
}
