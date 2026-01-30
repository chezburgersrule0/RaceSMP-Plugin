package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class MerfolkRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public MerfolkRace(RaceSMPPlugin plugin) {
        super("Merfolk", "Aquatic beings who thrive in water but suffer on land", 3);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill aqueousInstincts = new Skill(
            "aqueous_instincts",
            "Aqueous Instincts",
            "§bIn water: Dolphin's Grace, Conduit Power, Night Vision, Haste III\n§cOut of water: 5min=Weakness, 15min=Slowness, 30min=Damage\n§7Water droplet trail",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(aqueousInstincts);
        
        // Unlock 1: Echolocation
        Skill echolocation = new Skill(
            "echolocation",
            "Echolocation",
            "§7Highlight all creatures in 40 blocks\n§7Glowing for 15 seconds\n§7Only works in water\n§730 second cooldown",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.PRISMARINE, 32)
         .addRequirement(Material.HEART_OF_THE_SEA, 1);
        skills.add(echolocation);
        
        // Unlock 2: Trident Summon
        Skill tridentSummon = new Skill(
            "trident_summon",
            "Trident Summon",
            "§7Shoot 3 tridents rapidly at cursor\n§7Cannot be picked up\n§710 second cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.TRIDENT, 3)
         .addRequirement(Material.PRISMARINE_SHARD, 32);
        skills.add(tridentSummon);
        
        // Unlock 3: Bubble Shield
        Skill bubbleShield = new Skill(
            "bubble_shield",
            "Bubble Shield",
            "§7Water shield deflects 10 projectiles\n§7Lasts 1 minute\n§7Prevents fire (not lava)\n§7Uses water bucket if on land\n§730 second cooldown",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.WATER_BUCKET, 8)
         .addRequirement(Material.TURTLE_HELMET, 1);
        skills.add(bubbleShield);
        
        // Unlock 4: Moisture Absorption (Awakening)
        Skill moistureAbsorption = new Skill(
            "moisture_absorption",
            "Moisture Absorption (Awakening)",
            "§7Extract moisture from air\n§aPermanently removes land debuffs\n§bStill get water buffs when swimming",
            4,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.TRIDENT, 1);
        skills.add(moistureAbsorption);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Aqueous Instincts - Always active
        applyAqueousInstincts(player, unlockedSkills);
    }
    
    private void applyAqueousInstincts(Player player, Set<String> unlockedSkills) {
        boolean inWater = player.isInWater() || player.getLocation().getBlock().getType() == Material.WATER;
        boolean hasAwakening = unlockedSkills.contains("moisture_absorption");
        
        if (inWater) {
            // Apply water buffs
            player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 40, 0, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, 40, 0, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 2, false, false));
            
            // Reset out-of-water timer
            plugin.getDataManager().getPlayerData(player.getUniqueId()).setTimeOutOfWater(System.currentTimeMillis());
            
            // Water droplet trail
            if (player.getVelocity().lengthSquared() > 0.01) {
                player.getWorld().spawnParticle(Particle.WATER_DROP, player.getLocation(), 3, 0.3, 0.5, 0.3, 0);
                player.getWorld().spawnParticle(Particle.DRIPPING_WATER, player.getLocation().add(0, 1, 0), 2, 0.2, 0.2, 0.2, 0);
            }
        } else if (!hasAwakening) {
            // Apply land debuffs if awakening not unlocked
            long timeOutOfWater = System.currentTimeMillis() - plugin.getDataManager().getPlayerData(player.getUniqueId()).getTimeOutOfWater();
            
            // 5 minutes = Weakness
            if (timeOutOfWater >= 300000) { // 5 minutes
                player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 0, false, false));
            }
            
            // 15 minutes = Slowness
            if (timeOutOfWater >= 900000) { // 15 minutes
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0, false, false));
            }
            
            // 30 minutes = Damage
            if (timeOutOfWater >= 1800000) { // 30 minutes
                player.damage(2.0); // 1 heart
                player.getWorld().spawnParticle(Particle.WATER_BUBBLE, player.getLocation(), 10, 0.3, 0.5, 0.3);
            }
        }
        
        // Water droplet particles even on land (subtle)
        if (!inWater && Math.random() < 0.1) {
            player.getWorld().spawnParticle(Particle.WATER_DROP, 
                player.getLocation().add(0, 1, 0), 1, 0.2, 0.2, 0.2, 0);
        }
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.AQUA + "You are now a Merfolk!");
        player.sendMessage(ChatColor.BLUE + "The ocean calls to you...");
        
        // Initialize out-of-water timer
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setTimeOutOfWater(System.currentTimeMillis());
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.HEART_OF_THE_SEA;
    }
}
