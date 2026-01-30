package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public class AtherialRace extends Race {
    
    private RaceSMPPlugin plugin;
    
    public AtherialRace(RaceSMPPlugin plugin) {
        super("Atherial", "Beings from The Whitespace with space-warping abilities", 1);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill heartReverb = new Skill(
            "heart_reverb",
            "Heart Reverb",
            "§7Debuff: Bell sound + glowing every 5 minutes\n§aBuff: Entities within 2 blocks get glowing\n§c0.7x damage and 0.7x player scale",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(heartReverb);
        
        // Unlock 1: Rift Key
        Skill riftKey = new Skill(
            "rift_key",
            "Rift Key",
            "§7Creates a portal to The Whitespace\n§75 second windup, portal lasts 10 seconds\n§7Spawns at 0,0 in Whitespace",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 9)
         .addRequirement(Material.ENDER_PEARL, 4);
        skills.add(riftKey);
        
        // Unlock 2: Portal Jump
        Skill portalJump = new Skill(
            "portal_jump",
            "Portal Jump",
            "§7Medium leap ability\n§75 second cooldown\n§7Draws power from Whitespace",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.PHANTOM_MEMBRANE, 8);
        skills.add(portalJump);
        
        // Unlock 3: Memory Call
        Skill memoryCall = new Skill(
            "memory_call",
            "Memory Call",
            "§7Set waypoint and teleport to it\n§7Creates 4x4 circle with 5s windup\n§7Anyone in circle gets teleported",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.ECHO_SHARD, 4)
         .addRequirement(Material.ENDER_EYE, 1);
        skills.add(memoryCall);
        
        // Unlock 4: Mindspace (Awakening) + End Rod Trail (Vanity)
        Skill mindspace = new Skill(
            "mindspace",
            "Mindspace (Awakening)",
            "§7Gain the ability to fly in The Whitespace\n§7+ End rod particle trail when walking",
            4,
            Skill.SkillType.PASSIVE
        ).addRequirement(Material.DIAMOND_BLOCK, 3)
         .addRequirement(Material.NETHER_STAR, 1);
        skills.add(mindspace);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Heart Reverb - Always active
        applyHeartReverb(player);
        
        // Mindspace - Flight in Whitespace + End Rod Trail
        if (unlockedSkills.contains("mindspace")) {
            // Flight in Whitespace
            if (player.getWorld().getName().equals("racesmp_whitespace")) {
                player.setAllowFlight(true);
            } else {
                if (!player.getGameMode().equals(GameMode.CREATIVE) && !player.getGameMode().equals(GameMode.SPECTATOR)) {
                    player.setAllowFlight(false);
                }
            }
            
            // End rod trail (vanity effect)
            if (player.getVelocity().lengthSquared() > 0.01) { // If moving
                player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 1, 0.2, 0.2, 0.2, 0);
            }
        }
    }
    
    private void applyHeartReverb(Player player) {
        // Set player scale to 0.7
        try {
            player.getAttribute(Attribute.GENERIC_SCALE).setBaseValue(0.7);
            player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(
                player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).getDefaultValue() * 0.7
            );
        } catch (Exception e) {
            // Scale attribute might not be available in older versions
        }
        
        // Apply glowing to nearby entities
        for (Entity entity : player.getNearbyEntities(2, 2, 2)) {
            if (entity instanceof LivingEntity) {
                ((LivingEntity) entity).addPotionEffect(
                    new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false)
                );
            }
        }
        
        // Check for 5-minute bell sound
        long currentTime = System.currentTimeMillis();
        long lastTime = plugin.getDataManager().getPlayerData(player.getUniqueId()).getLastHeartReverbTime();
        
        if (currentTime - lastTime >= 300000) { // 5 minutes = 300000ms
            player.playSound(player.getLocation(), Sound.BLOCK_BELL_USE, 1.0f, 1.0f);
            player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20, 0, false, false));
            plugin.getDataManager().getPlayerData(player.getUniqueId()).setLastHeartReverbTime(currentTime);
        }
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.LIGHT_PURPLE + "You are now an Atherial!");
        player.sendMessage(ChatColor.GRAY + "You can feel the pull of The Whitespace...");
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.AMETHYST_SHARD;
    }
}
