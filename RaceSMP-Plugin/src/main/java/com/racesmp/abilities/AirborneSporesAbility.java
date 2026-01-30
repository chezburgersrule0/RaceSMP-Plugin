package com.racesmp.abilities;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

public class AirborneSporesAbility extends Ability {
    
    private RaceSMPPlugin plugin;
    
    public AirborneSporesAbility(RaceSMPPlugin plugin) {
        super("airborne_spores", "Airborne Spores", 0);
        this.plugin = plugin;
    }
    
    @Override
    public ItemStack getAbilityItem() {
        ItemStack item = new ItemStack(Material.BROWN_MUSHROOM);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_GREEN + "Airborne Spores");
        meta.setLore(Arrays.asList(
            ChatColor.GRAY + "Right-click to release spores",
            ChatColor.GRAY + "9x9 area: Poison + Nausea (3s)",
            ChatColor.YELLOW + "Cost: 2 mushroom points"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    @Override
    public void execute(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        if (data.getMushroomPoints() < 2) {
            player.sendMessage(ChatColor.RED + "Not enough mushroom points! (Need 2)");
            return;
        }
        
        // Remove 2 mushroom points
        data.removeMushroomPoints(2);
        
        // Apply effects in 9x9 area (4.5 block radius)
        for (Entity entity : player.getNearbyEntities(4.5, 4.5, 4.5)) {
            if (entity instanceof LivingEntity && entity != player) {
                LivingEntity target = (LivingEntity) entity;
                target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0)); // 3 seconds
                target.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 60, 0)); // 3 seconds
            }
        }
        
        // Visual and sound effects
        player.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, player.getLocation(), 50, 4.5, 2, 4.5, 0.1);
        player.playSound(player.getLocation(), Sound.BLOCK_GRASS_BREAK, 1.0f, 0.5f);
        
        player.sendMessage(ChatColor.DARK_GREEN + "Released airborne spores!");
    }
}
