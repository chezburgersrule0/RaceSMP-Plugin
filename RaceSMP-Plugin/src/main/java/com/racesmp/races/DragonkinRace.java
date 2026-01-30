package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class DragonkinRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public DragonkinRace(RaceSMPPlugin plugin) {
        super("Dragonkin", "Ancient dragon descendants with mastery of fire and flight", 1);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill fireblood = new Skill(
            "fireblood",
            "Fireblood",
            "§cFire immunity\n§c1 heart/sec damage in water\n§a1.5x scale, 1.25x gravity\n§6Fire particle trail",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(fireblood);
        
        // Unlock 1: Dragon's Wings
        Skill dragonsWings = new Skill(
            "dragons_wings",
            "Dragon's Wings",
            "§7Always fly like elytra (no item needed)\n§7Power bar: 10 points (1/sec regen)\n§7Space while flying = boost (4 points)",
            1,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.ELYTRA, 1)
         .addRequirement(Material.PHANTOM_MEMBRANE, 16);
        skills.add(dragonsWings);
        
        // Unlock 2: Firebreath
        Skill firebreath = new Skill(
            "firebreath",
            "Firebreath",
            "§7Shoot explosive fireball\n§c1-2 hearts damage\n§715 second cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.FIRE_CHARGE, 32)
         .addRequirement(Material.BLAZE_ROD, 8);
        skills.add(firebreath);
        
        // Unlock 3: Dragon Scales
        Skill dragonScales = new Skill(
            "dragon_scales",
            "Dragon Scales",
            "§7Grow protective scales\n§a+2 hearts (4 HP)",
            3,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.NETHERITE_SCRAP, 4)
         .addRequirement(Material.DRAGON_BREATH, 8);
        skills.add(dragonScales);
        
        // Unlock 4: Dominating Aura (Awakening)
        Skill dominatingAura = new Skill(
            "dominating_aura",
            "Dominating Aura (Awakening)",
            "§75 block radius gravity prison\n§7Forces entities down (can't jump)\n§7Lasts 5 seconds\n§730 second cooldown",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.DRAGON_EGG, 1);
        skills.add(dominatingAura);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Fireblood - Always active
        applyFireblood(player);
        
        // Dragon's Wings - Elytra flight
        if (unlockedSkills.contains("dragons_wings")) {
            applyDragonsWings(player);
        }
        
        // Dragon Scales - Extra hearts
        if (unlockedSkills.contains("dragon_scales")) {
            applyDragonScales(player);
        }
    }
    
    private void applyFireblood(Player player) {
        // Set scale to 1.5x
        try {
            player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(1.5);
        } catch (Exception e) {
            // Scale not available
        }
        
        // Apply gravity (slower fall = less gravity feel, but we want MORE)
        // Note: Can't directly modify gravity, so we'll handle in tick listener
        
        // Fire immunity
        player.setFireTicks(0);
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 40, 0, false, false));
        
        // Water damage check
        if (player.isInWater() || player.getLocation().getBlock().getType() == Material.WATER) {
            player.damage(2.0); // 1 heart = 2 damage
            player.getWorld().spawnParticle(Particle.WATER_BUBBLE, player.getLocation(), 10, 0.3, 0.5, 0.3);
        }
        
        // Fire trail
        if (player.getVelocity().lengthSquared() > 0.01) {
            player.getWorld().spawnParticle(Particle.FLAME, player.getLocation(), 2, 0.2, 0.1, 0.2, 0);
            player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 1, 0.2, 0.1, 0.2, 0);
        }
    }
    
    private void applyDragonsWings(Player player) {
        // Allow elytra flight even without wearing one
        if (player.isGliding()) {
            // They're already gliding, good
        } else if (player.isSneaking() && !player.isOnGround()) {
            // Not gliding but in air and sneaking - start gliding
            player.setGliding(true);
        }
    }
    
    private void applyDragonScales(Player player) {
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
        player.sendMessage(ChatColor.RED + "You are now a Dragonkin!");
        player.sendMessage(ChatColor.GOLD + "Feel the fire coursing through your veins...");
        
        // Initialize power bar to 10
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setPowerPoints(10);
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.FIRE_CHARGE;
    }
}
