package com.racesmp.managers;

import com.racesmp.RaceSMPPlugin;
import com.racesmp.abilities.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class AbilityManager {
    
    private RaceSMPPlugin plugin;
    private Map<String, Ability> abilities;
    private Map<UUID, Map<String, Long>> cooldowns;
    
    public AbilityManager(RaceSMPPlugin plugin) {
        this.plugin = plugin;
        this.abilities = new HashMap<>();
        this.cooldowns = new HashMap<>();
        
        registerAbilities();
    }
    
    private void registerAbilities() {
        // Atherial abilities
        abilities.put("rift_key", new RiftKeyAbility(plugin));
        abilities.put("portal_jump", new PortalJumpAbility(plugin));
        abilities.put("memory_call", new MemoryCallAbility(plugin));
        
        // Mycari abilities
        abilities.put("nutrient_storage", new NutrientStorageAbility(plugin));
        abilities.put("airborne_spores", new AirborneSporesAbility(plugin));
        abilities.put("chubby_shroom", new ChubbyShroomAbility(plugin));
        abilities.put("spore_summon", new SporeSummonAbility(plugin));
        abilities.put("shroom_halo", new ShroomHaloAbility(plugin));
        
        // Dragonkin abilities
        abilities.put("firebreath", new FirebreathAbility(plugin));
        abilities.put("dominating_aura", new DominatingAuraAbility(plugin));
        
        // Peregrine Falcon abilities
        abilities.put("divebomb", new DivebombAbility(plugin));
        abilities.put("willful_ascent", new WillfulAscentAbility(plugin));
        
        // Cyborg abilities
        abilities.put("overclock", new OverclockAbility(plugin));
        abilities.put("mega_beam", new MegaBeamAbility(plugin));
        abilities.put("last_resort", new LastResortAbility(plugin));
        
        // Merfolk abilities
        abilities.put("echolocation", new EcholocationAbility(plugin));
        abilities.put("trident_summon", new TridentSummonAbility(plugin));
        abilities.put("bubble_shield", new BubbleShieldAbility(plugin));
        
        // Hourfract abilities
        abilities.put("time_bump", new TimeBumpAbility(plugin));
        abilities.put("futurefold_blink", new FuturefoldBlinkAbility(plugin));
        abilities.put("time_stop", new TimeStopAbility(plugin));
        
        // Tempotist abilities
        abilities.put("music_surge", new MusicSurgeAbility(plugin));
        abilities.put("sharp_shot", new SharpShotAbility(plugin));
        abilities.put("crescendo_lift", new CrescendoLiftAbility(plugin));
        abilities.put("aria_ascension", new AriaAscensionAbility(plugin));
        
        // Mole abilities
        abilities.put("mole_hole_place", new MoleHolePlaceAbility(plugin));
        abilities.put("mole_hole_teleport", new MoleHoleTeleportAbility(plugin));
        abilities.put("mole_drill", new MoleDrillAbility(plugin));
        abilities.put("bombs_away", new BombsAwayAbility(plugin));
        
        // Blood Witch abilities
        abilities.put("curse_spell", new CurseSpellAbility(plugin));
        abilities.put("blood_loss_spell", new BloodLossSpellAbility(plugin));
        abilities.put("shadestep_spell", new ShadestepSpellAbility(plugin));
        abilities.put("blood_steal_spell", new BloodStealSpellAbility(plugin));
        abilities.put("blood_rush_spell", new BloodRushSpellAbility(plugin));
    }
    
    public Ability getAbility(String id) {
        return abilities.get(id);
    }
    
    public void giveAbilityItem(Player player, String abilityId) {
        Ability ability = abilities.get(abilityId);
        if (ability != null) {
            ItemStack item = ability.getAbilityItem();
            player.getInventory().addItem(item);
        }
    }
    
    public boolean isOnCooldown(Player player, String abilityId) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return false;
        
        Long endTime = playerCooldowns.get(abilityId);
        if (endTime == null) return false;
        
        return System.currentTimeMillis() < endTime;
    }
    
    public void setCooldown(Player player, String abilityId, long cooldownSeconds) {
        cooldowns.computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                 .put(abilityId, System.currentTimeMillis() + (cooldownSeconds * 1000));
    }
    
    public long getRemainingCooldown(Player player, String abilityId) {
        Map<String, Long> playerCooldowns = cooldowns.get(player.getUniqueId());
        if (playerCooldowns == null) return 0;
        
        Long endTime = playerCooldowns.get(abilityId);
        if (endTime == null) return 0;
        
        long remaining = endTime - System.currentTimeMillis();
        return remaining > 0 ? remaining / 1000 : 0;
    }
}
