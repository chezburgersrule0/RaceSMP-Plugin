package com.racesmp.models;

import org.bukkit.Location;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerData {
    
    private UUID uuid;
    private String raceName;
    private Set<String> unlockedSkills;
    private Location waypoint; // For Atherial Memory Call
    private long lastHeartReverbTime;
    
    // Mycari specific data
    private int mushroomPoints; // 0-10
    private long lastMushroomDropTime;
    private double chubbyScale; // Current scale bonus from Chubby Shroom
    private long chubbyEndTime; // When Chubby Shroom ends
    private int mushroomHaloCount; // Number of halo mushrooms active (0-5)
    private long mushroomHaloEndTime; // When halo expires
    
    // Dragonkin specific data
    private int powerPoints; // 0-10 for wing boost
    private long lastPowerRegen;
    private boolean wingBoosting; // Prevents spam boosting
    
    // Peregrine Falcon specific data
    private long timeEnteredWater; // For tracking water sinking
    
    // Cyborg specific data
    private int megaBeamCharge; // 0-100% charge for Mega Beam
    private boolean lastResortActive; // Whether Last Resort is active
    
    // Merfolk specific data
    private long timeOutOfWater; // For tracking land debuffs
    private int bubbleShieldProjectiles; // Projectiles deflected (max 10)
    private long bubbleShieldEndTime; // When shield expires
    
    // Hourfract specific data
    private java.util.Queue<org.bukkit.Location> locationHistory; // Last 5 seconds of locations
    private boolean timeStopActive; // Whether Time Stop is active
    
    // Tempotist specific data
    private long lastMusicNoteTime; // For 60-second note passive
    
    // Mole specific data
    private java.util.List<org.bukkit.Location> moleHoles; // Up to 3 teleport holes
    private boolean moleDrillActive; // Whether Mole Drill is active
    
    // Blood Witch specific data
    private int soulCount; // 0-25 for Soul Siphon
    private boolean shadestepActive; // Whether Shadestep is active
    private long lastSunlightDamage; // For sunlight damage timing
    private long fallenAngelCooldown; // 15 minute cooldown
    private java.util.UUID companionKittenUUID; // Black kitten companion
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.raceName = null;
        this.unlockedSkills = new HashSet<>();
        this.lastHeartReverbTime = 0;
        this.mushroomPoints = 0;
        this.lastMushroomDropTime = 0;
        this.chubbyScale = 0.0;
        this.chubbyEndTime = 0;
        this.mushroomHaloCount = 0;
        this.mushroomHaloEndTime = 0;
        this.powerPoints = 10;
        this.lastPowerRegen = System.currentTimeMillis();
        this.wingBoosting = false;
        this.timeEnteredWater = System.currentTimeMillis();
        this.megaBeamCharge = 0;
        this.lastResortActive = false;
        this.timeOutOfWater = System.currentTimeMillis();
        this.bubbleShieldProjectiles = 0;
        this.bubbleShieldEndTime = 0;
        this.locationHistory = new java.util.LinkedList<>();
        this.timeStopActive = false;
        this.lastMusicNoteTime = System.currentTimeMillis();
        this.moleHoles = new java.util.ArrayList<>();
        this.moleDrillActive = false;
        this.soulCount = 0;
        this.shadestepActive = false;
        this.lastSunlightDamage = 0;
        this.fallenAngelCooldown = 0;
        this.companionKittenUUID = null;
    }
    
    public UUID getUuid() {
        return uuid;
    }
    
    public String getRaceName() {
        return raceName;
    }
    
    public void setRaceName(String raceName) {
        this.raceName = raceName;
    }
    
    public boolean hasRace() {
        return raceName != null;
    }
    
    public Set<String> getUnlockedSkills() {
        return unlockedSkills;
    }
    
    public void unlockSkill(String skillId) {
        unlockedSkills.add(skillId);
    }
    
    public boolean hasSkill(String skillId) {
        return unlockedSkills.contains(skillId);
    }
    
    public Location getWaypoint() {
        return waypoint;
    }
    
    public void setWaypoint(Location waypoint) {
        this.waypoint = waypoint;
    }
    
    public long getLastHeartReverbTime() {
        return lastHeartReverbTime;
    }
    
    public void setLastHeartReverbTime(long time) {
        this.lastHeartReverbTime = time;
    }
    
    // Mycari getters and setters
    public int getMushroomPoints() {
        return mushroomPoints;
    }
    
    public void setMushroomPoints(int points) {
        this.mushroomPoints = Math.max(0, Math.min(10, points));
    }
    
    public void addMushroomPoints(int amount) {
        setMushroomPoints(mushroomPoints + amount);
    }
    
    public void removeMushroomPoints(int amount) {
        setMushroomPoints(mushroomPoints - amount);
    }
    
    public long getLastMushroomDropTime() {
        return lastMushroomDropTime;
    }
    
    public void setLastMushroomDropTime(long time) {
        this.lastMushroomDropTime = time;
    }
    
    public double getChubbyScale() {
        return chubbyScale;
    }
    
    public void setChubbyScale(double scale) {
        this.chubbyScale = scale;
    }
    
    public long getChubbyEndTime() {
        return chubbyEndTime;
    }
    
    public void setChubbyEndTime(long time) {
        this.chubbyEndTime = time;
    }
    
    public int getMushroomHaloCount() {
        return mushroomHaloCount;
    }
    
    public void setMushroomHaloCount(int count) {
        this.mushroomHaloCount = Math.max(0, Math.min(5, count));
    }
    
    public void addMushroomHalo() {
        setMushroomHaloCount(mushroomHaloCount + 1);
    }
    
    public long getMushroomHaloEndTime() {
        return mushroomHaloEndTime;
    }
    
    public void setMushroomHaloEndTime(long time) {
        this.mushroomHaloEndTime = time;
    }
    
    // Dragonkin getters and setters
    public int getPowerPoints() {
        return powerPoints;
    }
    
    public void setPowerPoints(int points) {
        this.powerPoints = Math.max(0, Math.min(10, points));
    }
    
    public void addPowerPoints(int amount) {
        setPowerPoints(powerPoints + amount);
    }
    
    public void removePowerPoints(int amount) {
        setPowerPoints(powerPoints - amount);
    }
    
    public long getLastPowerRegen() {
        return lastPowerRegen;
    }
    
    public void setLastPowerRegen(long time) {
        this.lastPowerRegen = time;
    }
    
    public boolean isWingBoosting() {
        return wingBoosting;
    }
    
    public void setWingBoosting(boolean boosting) {
        this.wingBoosting = boosting;
    }
    
    // Peregrine Falcon getters and setters
    public long getTimeEnteredWater() {
        return timeEnteredWater;
    }
    
    public void setTimeEnteredWater(long time) {
        this.timeEnteredWater = time;
    }
    
    // Cyborg getters and setters
    public int getMegaBeamCharge() {
        return megaBeamCharge;
    }
    
    public void setMegaBeamCharge(int charge) {
        this.megaBeamCharge = Math.max(0, Math.min(100, charge));
    }
    
    public void addMegaBeamCharge(int amount) {
        setMegaBeamCharge(megaBeamCharge + amount);
    }
    
    public boolean isLastResortActive() {
        return lastResortActive;
    }
    
    public void setLastResortActive(boolean active) {
        this.lastResortActive = active;
    }
    
    // Merfolk getters and setters
    public long getTimeOutOfWater() {
        return timeOutOfWater;
    }
    
    public void setTimeOutOfWater(long time) {
        this.timeOutOfWater = time;
    }
    
    public int getBubbleShieldProjectiles() {
        return bubbleShieldProjectiles;
    }
    
    public void setBubbleShieldProjectiles(int count) {
        this.bubbleShieldProjectiles = count;
    }
    
    public void incrementBubbleShieldProjectiles() {
        this.bubbleShieldProjectiles++;
    }
    
    public long getBubbleShieldEndTime() {
        return bubbleShieldEndTime;
    }
    
    public void setBubbleShieldEndTime(long time) {
        this.bubbleShieldEndTime = time;
    }
    
    public boolean hasBubbleShield() {
        return System.currentTimeMillis() < bubbleShieldEndTime && bubbleShieldProjectiles < 10;
    }
    
    // Hourfract getters and setters
    public void initializeLocationHistory() {
        this.locationHistory = new java.util.LinkedList<>();
    }
    
    public void addLocationToHistory(org.bukkit.Location location) {
        locationHistory.offer(location.clone());
        // Keep only last 5 seconds (5 locations)
        while (locationHistory.size() > 5) {
            locationHistory.poll();
        }
    }
    
    public org.bukkit.Location getLocationFromFiveSecondsAgo() {
        return locationHistory.peek(); // Get oldest location (5 seconds ago)
    }
    
    public boolean isTimeStopActive() {
        return timeStopActive;
    }
    
    public void setTimeStopActive(boolean active) {
        this.timeStopActive = active;
    }
    
    // Tempotist getters and setters
    public long getLastMusicNoteTime() {
        return lastMusicNoteTime;
    }
    
    public void setLastMusicNoteTime(long time) {
        this.lastMusicNoteTime = time;
    }
    
    // Mole getters and setters
    public void initializeMoleHoles() {
        this.moleHoles = new java.util.ArrayList<>();
    }
    
    public java.util.List<org.bukkit.Location> getMoleHoles() {
        return moleHoles;
    }
    
    public void addMoleHole(org.bukkit.Location location) {
        if (moleHoles.size() >= 3) {
            // Remove oldest hole
            moleHoles.remove(0);
        }
        moleHoles.add(location.clone());
    }
    
    public void removeMoleHole(int index) {
        if (index >= 0 && index < moleHoles.size()) {
            moleHoles.remove(index);
        }
    }
    
    public boolean isMoleDrillActive() {
        return moleDrillActive;
    }
    
    public void setMoleDrillActive(boolean active) {
        this.moleDrillActive = active;
    }
    
    // Blood Witch getters and setters
    public int getSoulCount() {
        return soulCount;
    }
    
    public void setSoulCount(int count) {
        this.soulCount = Math.max(0, Math.min(25, count));
    }
    
    public void incrementSoulCount() {
        if (soulCount < 25) {
            soulCount++;
        }
    }
    
    public void resetSoulCount() {
        this.soulCount = 0;
    }
    
    public boolean isShadestepActive() {
        return shadestepActive;
    }
    
    public void setShadestepActive(boolean active) {
        this.shadestepActive = active;
    }
    
    public long getLastSunlightDamage() {
        return lastSunlightDamage;
    }
    
    public void setLastSunlightDamage(long time) {
        this.lastSunlightDamage = time;
    }
    
    public long getFallenAngelCooldown() {
        return fallenAngelCooldown;
    }
    
    public void setFallenAngelCooldown(long time) {
        this.fallenAngelCooldown = time;
    }
    
    public java.util.UUID getCompanionKittenUUID() {
        return companionKittenUUID;
    }
    
    public void setCompanionKittenUUID(java.util.UUID uuid) {
        this.companionKittenUUID = uuid;
    }
}
