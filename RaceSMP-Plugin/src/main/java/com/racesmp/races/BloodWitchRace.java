package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Cat;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.Set;

public class BloodWitchRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public BloodWitchRace(RaceSMPPlugin plugin) {
        super("Blood Witch", "Vampiric witches who wield dark blood magic at the cost of their own life force", 1);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill immortality = new Skill(
            "immortality",
            "Immortality & Lifesteal",
            "§aNo hunger drain\n§a15% melee lifesteal\n§cDamage in sunlight (1❤/3s)\n§cCan't heal from food",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(immortality);
        
        // Unlock 1: Curse & Blood Loss
        Skill curseBloodLoss = new Skill(
            "curse_blood_loss",
            "Curse & Blood Loss",
            "§7Curse: Slowness II + Weakness (10s) (-2❤)\n§7Blood Loss: Deal 4 damage (-2❤)\n§715 second cooldown each",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.WITHER_SKELETON_SKULL, 1)
         .addRequirement(Material.FERMENTED_SPIDER_EYE, 16);
        skills.add(curseBloodLoss);
        
        // Unlock 2: Shadestep & Blood Steal
        Skill shadestepBloodSteal = new Skill(
            "shadestep_blood_steal",
            "Shadestep & Blood Steal",
            "§7Shadestep: Invisibility + Speed II (10s) (-2❤)\n§7Blood Steal: 5 dmg, kill=heal 5❤, miss=lose 5❤\n§715 second cooldown each",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.ENDER_PEARL, 16)
         .addRequirement(Material.SPIDER_EYE, 32);
        skills.add(shadestepBloodSteal);
        
        // Unlock 3: Blood Rush & Fallen Angel's Fury
        Skill bloodRushFury = new Skill(
            "blood_rush_fury",
            "Blood Rush & Fallen Angel's Fury",
            "§7Blood Rush: +50% attack speed (15s) (-10❤)\n§7Fury: Auto-trigger on fatal damage\n§7  1s windup → 10-block explosion\n§715min CD (Fury), 15s CD (Rush)",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.WEEPING_VINES, 64)
         .addRequirement(Material.NETHERITE_SCRAP, 4);
        skills.add(bloodRushFury);
        
        // Unlock 4: Soul Siphon (Awakening)
        Skill soulSiphon = new Skill(
            "soul_siphon",
            "Soul Siphon (Awakening)",
            "§7Each kill: +1% melee damage (max 24%)\n§725th kill: Next hit deals 20 dmg\n§7  + heals 25% enemy max HP (max 6❤)\n§7+ Black kitten companion",
            4,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.WITHER_SKELETON_SKULL, 3);
        skills.add(soulSiphon);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Immortality - Always active
        applyImmortality(player);
        
        // Soul Siphon passive effects
        if (unlockedSkills.contains("soul_siphon")) {
            applySoulSiphon(player);
        }
    }
    
    private void applyImmortality(Player player) {
        // Lock hunger at halfway (10 food level)
        player.setFoodLevel(10);
        player.setSaturation(5.0f);
        
        // Sunlight damage
        if (isInSunlight(player)) {
            long lastDamage = plugin.getDataManager().getPlayerData(player.getUniqueId()).getLastSunlightDamage();
            if (System.currentTimeMillis() - lastDamage >= 3000) { // 3 seconds
                player.damage(2.0); // 1 heart
                player.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, player.getLocation(), 5, 0.3, 0.5, 0.3);
                plugin.getDataManager().getPlayerData(player.getUniqueId()).setLastSunlightDamage(System.currentTimeMillis());
            }
        }
    }
    
    private boolean isInSunlight(Player player) {
        if (player.getWorld().getEnvironment() != World.Environment.NORMAL) {
            return false; // Not in overworld
        }
        
        long time = player.getWorld().getTime();
        if (time < 0 || time > 12300) {
            return false; // Not daytime (0-12300 is day)
        }
        
        // Check if player has blocks above them
        Location highest = player.getWorld().getHighestBlockAt(player.getLocation()).getLocation();
        return player.getLocation().getY() >= highest.getY();
    }
    
    private void applySoulSiphon(Player player) {
        // Spawn/maintain kitten companion (handled separately)
        // Soul damage bonus handled in DamageListener
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.DARK_RED + "You are now a Blood Witch!");
        player.sendMessage(ChatColor.RED + "Dark blood magic courses through your veins...");
        
        // Initialize blood witch data
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setSoulCount(0);
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setLastSunlightDamage(0);
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.REDSTONE;
    }
}
