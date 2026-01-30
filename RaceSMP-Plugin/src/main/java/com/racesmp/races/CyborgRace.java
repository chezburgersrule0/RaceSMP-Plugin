package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class CyborgRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public CyborgRace(RaceSMPPlugin plugin) {
        super("Cyborg", "Beings with motherboards as hearts, enhanced by technology", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill computerParts = new Skill(
            "computer_parts",
            "Computer Parts",
            "§c3 hearts/sec damage in water\n§a+5 hearts (10 HP) permanently\n§bElectric spark particles",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(computerParts);
        
        // Unlock 1: Overclock
        Skill overclock = new Skill(
            "overclock",
            "Overclock",
            "§7Speed I, Haste II, Strength I, Jump I\n§7Lasts 15 seconds\n§7Glowing for 5s after\n§745 second cooldown",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.REDSTONE_BLOCK, 8)
         .addRequirement(Material.REPEATER, 16);
        skills.add(overclock);
        
        // Unlock 2: Mega Beam
        Skill megaBeam = new Skill(
            "mega_beam",
            "Mega Beam",
            "§7Charge bar: 0-100% (eat redstone dust +5%)\n§7At 100%: Shoot massive blue beam\n§750 block range, huge knockback\n§74 second windup\n§72 minute cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.REDSTONE_BLOCK, 16)
         .addRequirement(Material.OBSERVER, 8);
        skills.add(megaBeam);
        
        // Unlock 3: Enhancing Module
        Skill enhancingModule = new Skill(
            "enhancing_module",
            "Enhancing Module",
            "§7Permanent night vision\n§7Permanent fire resistance\n§7Water damage: 3→0.5 hearts/sec",
            3,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.REDSTONE_LAMP, 16)
         .addRequirement(Material.NETHERITE_SCRAP, 4);
        skills.add(enhancingModule);
        
        // Unlock 4: Last Resort (Awakening)
        Skill lastResort = new Skill(
            "last_resort",
            "Last Resort (Awakening)",
            "§7Active for 5 seconds\n§7If health < 3 hearts:\n§a  - Regen 3 (3s)\n§c  - Lightning strike\n§e  - Absorption 2 (5s)\n§8  - Nausea (3s)\n§75 minute cooldown",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.LIGHTNING_ROD, 8);
        skills.add(lastResort);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Computer Parts - Always active
        applyComputerParts(player, unlockedSkills);
        
        // Enhancing Module - Night vision and fire resistance
        if (unlockedSkills.contains("enhancing_module")) {
            applyEnhancingModule(player);
        }
    }
    
    private void applyComputerParts(Player player, Set<String> unlockedSkills) {
        // +5 hearts permanently
        try {
            double baseHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getDefaultValue();
            player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(baseHealth + 10);
        } catch (Exception e) {
            // Ignore
        }
        
        // Water damage
        if (player.isInWater() || player.getLocation().getBlock().getType() == Material.WATER) {
            // 3 hearts/sec by default, 0.5 hearts/sec with Enhancing Module
            double damage = unlockedSkills.contains("enhancing_module") ? 1.0 : 6.0;
            player.damage(damage);
            
            // Electric sparks in water
            player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 5, 0.3, 0.5, 0.3);
            player.getWorld().spawnParticle(Particle.WAX_OFF, player.getLocation(), 3, 0.3, 0.5, 0.3);
        }
        
        // Electric spark particles when moving
        if (player.getVelocity().lengthSquared() > 0.01) {
            if (Math.random() < 0.3) { // 30% chance per tick
                player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, 
                    player.getLocation().add(0, 1, 0), 1, 0.2, 0.3, 0.2, 0);
            }
        }
    }
    
    private void applyEnhancingModule(Player player) {
        // Permanent night vision
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false));
        
        // Permanent fire resistance
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 400, 0, false, false));
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.AQUA + "You are now a Cyborg!");
        player.sendMessage(ChatColor.GRAY + "Feel the electricity coursing through your circuits...");
        
        // Initialize mega beam charge to 0
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setMegaBeamCharge(0);
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.REDSTONE_BLOCK;
    }
}
