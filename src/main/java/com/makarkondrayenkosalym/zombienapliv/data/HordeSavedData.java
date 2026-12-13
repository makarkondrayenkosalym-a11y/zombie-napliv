package com.makarkondrayenkosalym.zombienapliv.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class HordeSavedData extends SavedData {
    private static final String DATA_NAME = "zombie_napliv_horde";
    private int currentNight;
    private int lastHordeSize;
    private int lastWaveRewardedNight;
    // Last 20-wave giant milestone successfully added to the world.
    private int lastGiantWaveSpawned;
    // 0 = automatic progression; 1..300 = manually selected horde strength level.
    private int powerOverride;
    // Dedicated persisted shop/perk gate, separate from the displayed world-night counter.
    private int shopUnlockOverride;
    private long lastTriggeredDay = -1L;
    // Persisted game-time of the last successful reinforcement wave; -1 means legacy/uninitialized.
    private long lastReinforcementGameTime = -1L;
    private boolean enabled = true;
    private int sizeOverride;
    private String difficulty = "normal";
    private boolean blockBreakingEnabled = true;
    private boolean stoneBreachEnabled = true;
    private boolean blockBuildingEnabled = true;
    private boolean noiseEnabled = true;

    public static HordeSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(HordeSavedData::load, HordeSavedData::new, DATA_NAME);
    }

    public static HordeSavedData load(CompoundTag tag) {
        HordeSavedData data = new HordeSavedData();
        data.currentNight = Math.max(0, tag.getInt("CurrentNight"));
        data.lastHordeSize = Math.max(0, tag.getInt("LastHordeSize"));
        data.lastGiantWaveSpawned = Math.max(0, tag.getInt("LastGiantWaveSpawned"));
        data.powerOverride = Math.max(0, Math.min(300, tag.getInt("PowerOverride")));
        // Migrate old worlds: PowerOverride was the previous source for this tier.
        data.shopUnlockOverride = tag.contains("ShopUnlockOverride")
                ? Math.max(0, Math.min(300, tag.getInt("ShopUnlockOverride")))
                : data.powerOverride;
        data.lastTriggeredDay = tag.getLong("LastTriggeredDay");
        // Legacy worlds start at the current wave to avoid a surprise back-payment on upgrade.
        data.lastWaveRewardedNight = tag.contains("LastWaveRewardedNight")
                ? Math.max(0, tag.getInt("LastWaveRewardedNight")) : data.currentNight;
        data.lastReinforcementGameTime = tag.contains("LastReinforcementGameTime")
                ? Math.max(-1L, tag.getLong("LastReinforcementGameTime")) : -1L;
        data.enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        data.sizeOverride = Math.max(0, Math.min(60, tag.getInt("SizeOverride")));
        String savedDifficulty = tag.getString("Difficulty");
        if (savedDifficulty.equals("easy") || savedDifficulty.equals("normal") || savedDifficulty.equals("hard")) {
            data.difficulty = savedDifficulty;
        }
        data.blockBreakingEnabled = !tag.contains("BlockBreakingEnabled") || tag.getBoolean("BlockBreakingEnabled");
        data.stoneBreachEnabled = !tag.contains("StoneBreachEnabled") || tag.getBoolean("StoneBreachEnabled");
        data.blockBuildingEnabled = !tag.contains("BlockBuildingEnabled") || tag.getBoolean("BlockBuildingEnabled");
        data.noiseEnabled = !tag.contains("NoiseEnabled") || tag.getBoolean("NoiseEnabled");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("CurrentNight", currentNight);
        tag.putInt("LastHordeSize", lastHordeSize);
        tag.putInt("LastGiantWaveSpawned", lastGiantWaveSpawned);
        tag.putInt("PowerOverride", powerOverride);
        tag.putInt("ShopUnlockOverride", shopUnlockOverride);
        tag.putLong("LastTriggeredDay", lastTriggeredDay);
        tag.putInt("LastWaveRewardedNight", lastWaveRewardedNight);
        tag.putLong("LastReinforcementGameTime", lastReinforcementGameTime);
        tag.putBoolean("Enabled", enabled);
        tag.putInt("SizeOverride", sizeOverride);
        tag.putString("Difficulty", difficulty);
        tag.putBoolean("BlockBreakingEnabled", blockBreakingEnabled);
        tag.putBoolean("StoneBreachEnabled", stoneBreachEnabled);
        tag.putBoolean("BlockBuildingEnabled", blockBuildingEnabled);
        tag.putBoolean("NoiseEnabled", noiseEnabled);
        return tag;
    }

    public int getCurrentNight() { return currentNight; }
    public void setCurrentNight(int value) {
        int nextNight = Math.max(0, value);
        // An intentional progression reset also resets the payout boundary,
        // so replaying a lower wave does not get stuck behind an old marker.
        if (nextNight < currentNight) {
            lastWaveRewardedNight = Math.min(lastWaveRewardedNight, nextNight);
        }
        currentNight = nextNight;
        setDirty();
    }
    public int getLastHordeSize() { return lastHordeSize; }
    public void setLastHordeSize(int value) { lastHordeSize = Math.max(0, Math.min(100, value)); setDirty(); }
    public int getLastGiantWaveSpawned() { return lastGiantWaveSpawned; }
    public void setLastGiantWaveSpawned(int value) {
        lastGiantWaveSpawned = Math.max(lastGiantWaveSpawned, Math.max(0, value));
        setDirty();
    }
    public int getPowerOverride() { return powerOverride; }
    public int getEffectivePowerLevel() {
        int manualLevel = Math.max(powerOverride, shopUnlockOverride);
        return manualLevel > 0 ? manualLevel : Math.max(1, currentNight);
    }

    /**
     * Shop/perk gates are independent of the displayed world-night counter.
     * Manual strength 100 unlocks everything through tier 100 even while the
     * actual survival progression is still on night 1.
     */
    public int getEffectiveUnlockLevel() {
        int manualLevel = Math.max(powerOverride, shopUnlockOverride);
        return manualLevel > 0 ? Math.max(manualLevel, currentNight) : Math.max(1, currentNight);
    }

    public String getEffectiveUnlockSource() {
        return Math.max(powerOverride, shopUnlockOverride) > 0 ? "ручная сила" : "авто, волна мира";
    }

    public void setPowerOverride(int value) {
        int level = Math.max(0, Math.min(300, value));
        powerOverride = level;
        shopUnlockOverride = level;
        setDirty();
    }
    public void resetPowerOverride() {
        powerOverride = 0;
        shopUnlockOverride = 0;
        setDirty();
    }
    public int advanceNight() { currentNight++; setDirty(); return currentNight; }
    public long getLastTriggeredDay() { return lastTriggeredDay; }
    public long getLastReinforcementGameTime() { return lastReinforcementGameTime; }
    public boolean hasLastReinforcementTimestamp() { return lastReinforcementGameTime >= 0L; }
    public void setLastReinforcementGameTime(long value) { lastReinforcementGameTime = Math.max(-1L, value); setDirty(); }
    public void setLastTriggeredDay(long value) { lastTriggeredDay = value; setDirty(); }
    public int getLastWaveRewardedNight() { return lastWaveRewardedNight; }
    public void setLastWaveRewardedNight(int value) {
        lastWaveRewardedNight = Math.max(lastWaveRewardedNight, Math.max(0, value));
        setDirty();
    }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean value) { enabled = value; setDirty(); }
    public void toggleEnabled() { setEnabled(!enabled); }
    public int getSizeOverride() { return sizeOverride; }
    public void setSizeOverride(int value) { sizeOverride = Math.max(0, Math.min(60, value)); setDirty(); }
    public void cycleSizeOverride() {
        sizeOverride = switch (sizeOverride) { case 0 -> 20; case 20 -> 40; case 40 -> 60; default -> 0; };
        setDirty();
    }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String value) {
        if (value.equals("easy") || value.equals("normal") || value.equals("hard")) { difficulty = value; setDirty(); }
    }
    public void cycleDifficulty() {
        difficulty = switch (difficulty) { case "easy" -> "normal"; case "normal" -> "hard"; default -> "easy"; };
        setDirty();
    }
    public boolean isBlockBreakingEnabled() { return blockBreakingEnabled; }
    public void toggleBlockBreaking() { blockBreakingEnabled = !blockBreakingEnabled; setDirty(); }
    public boolean isStoneBreachEnabled() { return stoneBreachEnabled; }
    public void toggleStoneBreach() { stoneBreachEnabled = !stoneBreachEnabled; setDirty(); }
    public boolean isBlockBuildingEnabled() { return blockBuildingEnabled; }
    public void toggleBlockBuilding() { blockBuildingEnabled = !blockBuildingEnabled; setDirty(); }
    public boolean isNoiseEnabled() { return noiseEnabled; }
    public void toggleNoise() { noiseEnabled = !noiseEnabled; setDirty(); }

    public void resetProgress() {
        currentNight = 0;
        lastHordeSize = 0;
        lastGiantWaveSpawned = 0;
        lastWaveRewardedNight = 0;
        lastTriggeredDay = -1L;
        lastReinforcementGameTime = -1L;
        sizeOverride = 0;
        powerOverride = 0;
        shopUnlockOverride = 0;
        difficulty = "normal";
        setDirty();
    }
}
