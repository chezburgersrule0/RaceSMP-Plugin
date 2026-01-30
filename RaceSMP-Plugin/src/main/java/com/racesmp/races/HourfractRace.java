package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class HourfractRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public HourfractRace(RaceSMPPlugin plugin) {
        super("Hourfract", "Fourth-dimensional beings who manipulate time itself", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill timesRestraints = new Skill(
            "times_restraints",
            "Time's Restraints",
            "§70.7x scale (smaller)\n§70.7x damage dealt (weaker)\n§aPermanent night vision\n§fWhite particle trail",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(timesRestraints);
        
        // Unlock 1: Time Bump
        Skill timeBump = new Skill(
            "time_bump",
            "Time Bump",
            "§7Teleport to where you were 5 seconds ago\n§7Coordinates recorded every second\n§710 second cooldown",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.CLOCK, 4)
         .addRequirement(Material.ENDER_PEARL, 16);
        skills.add(timeBump);
        
        // Unlock 2: Futurefold Blink
        Skill futurefoldBlink = new Skill(
            "futurefold_blink",
            "Futurefold Blink",
            "§7Speed 4 for 1 second\n§75 second cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.SUGAR, 64)
         .addRequirement(Material.RABBIT_FOOT, 8);
        skills.add(futurefoldBlink);
        
        // Unlock 3: Time Stop
        Skill timeStop = new Skill(
            "time_stop",
            "Time Stop",
            "§7Freeze 5x5 area for 2 seconds\n§7Entities & arrows: 0 gravity, no motion\n§7Moves with you\n§710 second cooldown",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.CLOCK, 8)
         .addRequirement(Material.RECOVERY_COMPASS, 4);
        skills.add(timeStop);
        
        // Unlock 4: Temporal Reverb (Awakening)
        Skill temporalReverb = new Skill(
            "temporal_reverb",
            "Temporal Reverb (Awakening)",
            "§7Passive 1x1 projectile freeze\n§7Freezes incoming projectiles\n§7Follows you automatically",
            4,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.RECOVERY_COMPASS, 1);
        skills.add(temporalReverb);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Time's Restraints - Always active
        applyTimesRestraints(player);
        
        // Temporal Reverb - Awakening passive
        if (unlockedSkills.contains("temporal_reverb")) {
            applyTemporalReverb(player);
        }
    }
    
    private void applyTimesRestraints(Player player) {
        // 0.7x scale
        try {
            player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(0.7);
        } catch (Exception e) {
            // Scale not available
        }
        
        // Permanent night vision
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false));
        
        // White particle trail (time particles)
        if (player.getVelocity().lengthSquared() > 0.01) {
            if (Math.random() < 0.3) {
                player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 1, 0.2, 0.3, 0.2, 0);
                player.getWorld().spawnParticle(Particle.WHITE_SMOKE, player.getLocation(), 1, 0.1, 0.1, 0.1, 0);
            }
        }
    }
    
    private void applyTemporalReverb(Player player) {
        // Passive projectile freeze handled in ProjectileListener
        // Visual effect for the temporal field
        if (Math.random() < 0.1) {
            player.getWorld().spawnParticle(Particle.END_ROD, 
                player.getLocation().add(0, 1, 0), 2, 0.5, 0.5, 0.5, 0);
        }
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.WHITE + "You are now a Hourfract!");
        player.sendMessage(ChatColor.GRAY + "Time bends to your will...");
        
        // Initialize location history (for Time Bump)
        plugin.getDataManager().getPlayerData(player.getUniqueId()).initializeLocationHistory();
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.CLOCK;
    }
}
