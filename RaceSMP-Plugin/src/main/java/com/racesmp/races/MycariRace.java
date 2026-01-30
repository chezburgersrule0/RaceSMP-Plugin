package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class MycariRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public MycariRace(RaceSMPPlugin plugin) {
        super("Mycari", "Fungal beings who harness the power of mushrooms", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill fungalOrigins = new Skill(
            "fungal_origins",
            "Fungal Origins",
            "§70.7x player scale\n§aPassively drop mushrooms every 45 seconds",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(fungalOrigins);
        
        // Unlock 1: Nutrient Storage
        Skill nutrientStorage = new Skill(
            "nutrient_storage",
            "Nutrient Storage",
            "§7Gain mushroom bar (max 10 points)\n§7Eat mushrooms to fill the bar\n§7Ability: Convert 1 point → 1 hunger bar",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 12)
         .addRequirement(Material.RED_MUSHROOM, 16)
         .addRequirement(Material.BROWN_MUSHROOM, 16);
        skills.add(nutrientStorage);
        
        // Unlock 2: Airborne Spores
        Skill airborneSpores = new Skill(
            "airborne_spores",
            "Airborne Spores",
            "§7Costs: 2 mushroom points\n§79x9 area poison + nausea (3 seconds)\n§7No cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 18)
         .addRequirement(Material.SPIDER_EYE, 8)
         .addRequirement(Material.FERMENTED_SPIDER_EYE, 4);
        skills.add(airborneSpores);
        
        // Unlock 3: Chubby Shroom
        Skill chubbyShroom = new Skill(
            "chubby_shroom",
            "Chubby Shroom",
            "§7Costs: 1 point per +0.1 scale (stackable)\n§7Lasts 1 minute per stack\n§7Gain reach + slowness\n§7Fart explosion on end (true damage)",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.SLIME_BLOCK, 16)
         .addRequirement(Material.PISTON, 8);
        skills.add(chubbyShroom);
        
        // Unlock 4: Spore Summon + Shroom Halo (Awakening)
        Skill sporeSummon = new Skill(
            "spore_summon",
            "Spore Summon + Shroom Halo (Awakening)",
            "§7Spore Summon: 5 points → summon bogged (1 min)\n§7Shroom Halo: 2 points per mushroom (+2 HP)\n§7Max 5 mushrooms orbiting = +10 HP (10 min)\n§7+ Green particle trail",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 4)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.MUSHROOM_STEM, 32);
        skills.add(sporeSummon);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Fungal Origins - Always active
        applyFungalOrigins(player);
        
        // Shroom Halo particle trail (if awakening unlocked and halo active)
        if (unlockedSkills.contains("spore_summon")) {
            int haloCount = plugin.getDataManager().getPlayerData(player.getUniqueId()).getMushroomHaloCount();
            if (haloCount > 0) {
                // Green particle trail
                if (player.getVelocity().lengthSquared() > 0.01) {
                    player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation(), 2, 0.2, 0.1, 0.2, 0);
                }
            }
        }
    }
    
    private void applyFungalOrigins(Player player) {
        // Set player scale to 0.7
        try {
            player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(0.7);
        } catch (Exception e) {
            // Scale attribute might not be available in older versions
        }
        
        // Passive mushroom dropping (handled in PlayerTickListener with timer)
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.GREEN + "You are now a Mycari!");
        player.sendMessage(ChatColor.GRAY + "You can feel the mycelium flowing through you...");
        
        // Initialize mushroom points to 0
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setMushroomPoints(0);
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.RED_MUSHROOM_BLOCK;
    }
}
