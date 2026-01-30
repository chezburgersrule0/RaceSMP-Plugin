package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class MoleRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public MoleRace(RaceSMPPlugin plugin) {
        super("Mole", "Underground dwellers who tunnel through earth with ease", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill diggerOfTheEarth = new Skill(
            "digger_of_the_earth",
            "Digger of the Earth",
            "§aPermanent Haste III\n§7Dirt particle trail",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(diggerOfTheEarth);
        
        // Unlock 1: Mole Hole
        Skill moleHole = new Skill(
            "mole_hole",
            "Mole Hole",
            "§7Place up to 3 teleport holes\n§7Right-click to place hole\n§7Right-click menu to teleport\n§7No cooldown",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.ENDER_PEARL, 16)
         .addRequirement(Material.DIRT, 64);
        skills.add(moleHole);
        
        // Unlock 2: Mole Drill
        Skill moleDrill = new Skill(
            "mole_drill",
            "Mole Drill",
            "§7Instant mine 3x3 tunnel for 5 seconds\n§7Hit entity = 2 hearts, stops ability\n§720 second cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.NETHERITE_PICKAXE, 1)
         .addRequirement(Material.TNT, 16);
        skills.add(moleDrill);
        
        // Unlock 3: Weakness' to Strengths
        Skill weaknessToStrengths = new Skill(
            "weakness_to_strengths",
            "Weakness' to Strengths",
            "§aPermanent Night Vision\n§aPermanent Strength I",
            3,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.GOLDEN_CARROT, 32)
         .addRequirement(Material.BLAZE_POWDER, 16);
        skills.add(weaknessToStrengths);
        
        // Unlock 4: Bombs Away (Awakening)
        Skill bombsAway = new Skill(
            "bombs_away",
            "Bombs Away!! (Awakening)",
            "§7Throw TNT toward cursor\n§7Explodes on impact\n§c10 second cooldown",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.TNT, 64);
        skills.add(bombsAway);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Digger of the Earth - Always active
        applyDiggerOfTheEarth(player);
        
        // Weakness' to Strengths
        if (unlockedSkills.contains("weakness_to_strengths")) {
            applyWeaknessToStrengths(player);
        }
    }
    
    private void applyDiggerOfTheEarth(Player player) {
        // Permanent Haste III
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 2, false, false));
        
        // Dirt particle trail
        if (player.getVelocity().lengthSquared() > 0.01) {
            if (Math.random() < 0.3) {
                player.getWorld().spawnParticle(Particle.BLOCK, player.getLocation(), 2, 0.2, 0.1, 0.2, 0, 
                    Material.DIRT.createBlockData());
                player.getWorld().spawnParticle(Particle.ITEM, player.getLocation(), 1, 0.2, 0.1, 0.2, 0,
                    new org.bukkit.inventory.ItemStack(Material.DIRT));
            }
        }
    }
    
    private void applyWeaknessToStrengths(Player player) {
        // Permanent Night Vision
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false));
        
        // Permanent Strength I
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 0, false, false));
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.GOLD + "You are now a Mole!");
        player.sendMessage(ChatColor.GRAY + "The earth welcomes you...");
        
        // Initialize mole holes list
        plugin.getDataManager().getPlayerData(player.getUniqueId()).initializeMoleHoles();
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.DIRT;
    }
}
