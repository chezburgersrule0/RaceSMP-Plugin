package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Set;

public class PeregrineFalconRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public PeregrineFalconRace(RaceSMPPlugin plugin) {
        super("Peregrine Falcon", "Swift aerial hunters with unmatched diving speed", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill aerialAncestry = new Skill(
            "aerial_ancestry",
            "Aerial Ancestry",
            "§cSink in water after 5 seconds\n§a0.8x gravity (lighter fall)\n§7Wind particle trail",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(aerialAncestry);
        
        // Unlock 1: Mayfly
        Skill mayfly = new Skill(
            "mayfly",
            "Mayfly",
            "§7Always fly like elytra (no item needed)\n§7Power bar: 10 points (1/sec regen)\n§7Space while flying = boost (4 points)",
            1,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.ELYTRA, 1)
         .addRequirement(Material.FEATHER, 32);
        skills.add(mayfly);
        
        // Unlock 2: Armored Feathers
        Skill armoredFeathers = new Skill(
            "armored_feathers",
            "Armored Feathers",
            "§7Reinforce your feathers\n§a+2 hearts (4 HP)",
            2,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.IRON_BLOCK, 8)
         .addRequirement(Material.FEATHER, 64);
        skills.add(armoredFeathers);
        
        // Unlock 3: Divebomb
        Skill divebomb = new Skill(
            "divebomb",
            "Divebomb",
            "§7Triple gravity dive for 2 seconds\n§cDangerous while flying!\n§710 second cooldown",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.ANVIL, 3)
         .addRequirement(Material.WIND_CHARGE, 16);
        skills.add(divebomb);
        
        // Unlock 4: Willful Ascent (Awakening)
        Skill willfulAscent = new Skill(
            "willful_ascent",
            "Willful Ascent (Awakening)",
            "§7Levitation 50 for 1 second\n§7Shoots you upward rapidly\n§715 second cooldown",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 4)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.BREEZE_ROD, 8);
        skills.add(willfulAscent);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Aerial Ancestry - Always active
        applyAerialAncestry(player);
        
        // Mayfly - Elytra flight
        if (unlockedSkills.contains("mayfly")) {
            applyMayfly(player);
        }
        
        // Armored Feathers - Extra hearts
        if (unlockedSkills.contains("armored_feathers")) {
            applyArmoredFeathers(player);
        }
    }
    
    private void applyAerialAncestry(Player player) {
        // Reduced gravity (0.8x = falls slower)
        // This is handled in PlayerTickListener
        
        // Water sinking mechanic
        if (player.isInWater() || player.getLocation().getBlock().getType() == Material.WATER) {
            long timeInWater = System.currentTimeMillis() - plugin.getDataManager().getPlayerData(player.getUniqueId()).getTimeEnteredWater();
            
            if (timeInWater >= 5000) { // 5 seconds
                // Sink with strong downward force
                Vector velocity = player.getVelocity();
                velocity.setY(-0.5); // Strong downward force
                player.setVelocity(velocity);
                
                // Show drowning particles
                if (timeInWater % 1000 < 50) { // Every second
                    player.getWorld().spawnParticle(Particle.WATER_BUBBLE, player.getLocation(), 10, 0.3, 0.5, 0.3);
                }
            }
        } else {
            // Reset water timer when not in water
            plugin.getDataManager().getPlayerData(player.getUniqueId()).setTimeEnteredWater(System.currentTimeMillis());
        }
        
        // Wind particle trail
        if (player.getVelocity().lengthSquared() > 0.01) {
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 1, 0.2, 0.1, 0.2, 0);
            player.getWorld().spawnParticle(Particle.WHITE_SMOKE, player.getLocation(), 1, 0.2, 0.1, 0.2, 0);
        }
    }
    
    private void applyMayfly(Player player) {
        // Allow elytra flight even without wearing one
        if (player.isGliding()) {
            // Already gliding
        } else if (player.isSneaking() && !player.isOnGround()) {
            // Start gliding
            player.setGliding(true);
        }
    }
    
    private void applyArmoredFeathers(Player player) {
        // Add 2 hearts (4 HP)
        try {
            double baseHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getDefaultValue();
            player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(baseHealth + 4);
        } catch (Exception e) {
            // Ignore
        }
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.AQUA + "You are now a Peregrine Falcon!");
        player.sendMessage(ChatColor.GRAY + "Feel the wind beneath your wings...");
        
        // Initialize power bar and water timer
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setPowerPoints(10);
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setTimeEnteredWater(System.currentTimeMillis());
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.FEATHER;
    }
}
