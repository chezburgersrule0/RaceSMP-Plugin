package com.racesmp.races;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.models.Skill;
import org.bukkit.*;
import org.bukkit.entity.Player;

import java.util.Random;
import java.util.Set;

public class TempotistRace extends Race {
    
    private RaceSMPPlugin plugin;
    private Random random = new Random();
    
    public TempotistRace(RaceSMPPlugin plugin) {
        super("Tempotist", "Musical beings who harness the power of sound and melody", 2);
        this.plugin = plugin;
    }
    
    @Override
    protected void initializeSkills() {
        // Starting skill (Level 0)
        Skill undeniablePassion = new Skill(
            "undeniable_passion",
            "Undeniable Passion",
            "§7Sing random note every 60 seconds\n§eBlack & yellow music notes circle you",
            0,
            Skill.SkillType.PASSIVE
        );
        skills.add(undeniablePassion);
        
        // Unlock 1: Music Surge
        Skill musicSurge = new Skill(
            "music_surge",
            "Music Surge",
            "§7High-pitched note\n§7Knockback all entities (10 blocks)\n§715 second cooldown",
            1,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 16)
         .addRequirement(Material.NOTE_BLOCK, 8)
         .addRequirement(Material.ECHO_SHARD, 4);
        skills.add(musicSurge);
        
        // Unlock 2: Sharp Shot
        Skill sharpShot = new Skill(
            "sharp_shot",
            "Sharp Shot",
            "§7Shoot music note projectile\n§7Explodes on impact (damage)\n§715 second cooldown",
            2,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 24)
         .addRequirement(Material.MUSIC_DISC_5, 1)
         .addRequirement(Material.TNT, 8);
        skills.add(sharpShot);
        
        // Unlock 3: Crescendo Lift
        Skill crescendoLift = new Skill(
            "crescendo_lift",
            "Crescendo Lift",
            "§7Note tornado lifts you up\n§7Levitation 4 for 3 seconds\n§7Plays crescendo tune\n§710 second cooldown",
            3,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND, 32)
         .addRequirement(Material.GOAT_HORN, 4)
         .addRequirement(Material.FEATHER, 32);
        skills.add(crescendoLift);
        
        // Unlock 4: Aria Ascension (Awakening)
        Skill ariaAscension = new Skill(
            "aria_ascension",
            "Aria Ascension (Awakening)",
            "§7Three-note combo (10x10 area):\n§71. High note → drag up\n§72. Low note → lightning strike\n§73. Low note → 4x gravity slam\n§72 minute cooldown",
            4,
            Skill.SkillType.ABILITY
        ).addRequirement(Material.DIAMOND_BLOCK, 5)
         .addRequirement(Material.NETHER_STAR, 1)
         .addRequirement(Material.MUSIC_DISC_PIGSTEP, 1);
        skills.add(ariaAscension);
    }
    
    @Override
    public void applyPassiveEffects(Player player, Set<String> unlockedSkills) {
        // Undeniable Passion - Always active
        applyUndeniablePassion(player);
    }
    
    private void applyUndeniablePassion(Player player) {
        long currentTime = System.currentTimeMillis();
        long lastNote = plugin.getDataManager().getPlayerData(player.getUniqueId()).getLastMusicNoteTime();
        
        // Play random note every 60 seconds
        if (currentTime - lastNote >= 60000) {
            playRandomNote(player);
            plugin.getDataManager().getPlayerData(player.getUniqueId()).setLastMusicNoteTime(currentTime);
        }
        
        // Music note particles circling player
        if (currentTime % 50 < 20) { // Visual effect
            double angle = (currentTime % 360) * Math.PI / 180;
            double x = Math.cos(angle) * 1.0;
            double z = Math.sin(angle) * 1.0;
            Location particleLoc = player.getLocation().add(x, 1.5, z);
            
            // Alternate black and yellow notes
            if ((currentTime / 100) % 2 == 0) {
                player.getWorld().spawnParticle(Particle.NOTE, particleLoc, 1, 0, 0, 0, 0);
            } else {
                player.getWorld().spawnParticle(Particle.NOTE, particleLoc, 1, 0, 0, 0, 1);
            }
        }
    }
    
    private void playRandomNote(Player player) {
        // Play random musical note
        Note.Tone[] tones = Note.Tone.values();
        Note.Tone randomTone = tones[random.nextInt(tones.length)];
        int randomOctave = random.nextInt(3);
        
        Note note = new Note(randomOctave, randomTone, false);
        player.playNote(player.getLocation(), Instrument.PIANO, note);
        
        // Visual effect
        player.getWorld().spawnParticle(Particle.NOTE, player.getLocation().add(0, 2, 0), 10, 0.5, 0.5, 0.5, 1);
    }
    
    @Override
    public void onRaceSelected(Player player) {
        player.sendMessage(ChatColor.YELLOW + "You are now a Tempotist!");
        player.sendMessage(ChatColor.GOLD + "Music flows through your very being...");
        
        // Initialize music note timer
        plugin.getDataManager().getPlayerData(player.getUniqueId()).setLastMusicNoteTime(System.currentTimeMillis());
    }
    
    @Override
    public Material getGemMaterial() {
        return Material.NOTE_BLOCK;
    }
}
