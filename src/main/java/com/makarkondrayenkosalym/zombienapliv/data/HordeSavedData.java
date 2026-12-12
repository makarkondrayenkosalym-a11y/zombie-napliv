package com.makarkondrayenkosalym.zombienapliv.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class HordeSavedData extends SavedData {
    private static final String DATA_NAME = "zombie_napliv_horde";

    private int currentNight;
    private long lastTriggeredDay = -1L;
    private boolean enabled = true;
    private int sizeOverride;
    private String difficulty = "normal";

    public static HordeSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                HordeSavedData::load,
                HordeSavedData::new,
                DATA_NAME
        );
    }

    public static HordeSavedData load(CompoundTag tag) {
        HordeSavedData data = new HordeSavedData();
        data.currentNight = Math.max(0, tag.getInt("CurrentNight"));
        data.lastTriggeredDay = tag.getLong("LastTriggeredDay");
        data.enabled = !tag.contains("Enabled") || tag.getBoolean("Enabled");
        data.sizeOverride = Math.max(0, tag.getInt("SizeOverride"));
        String savedDifficulty = tag.getString("Difficulty");
        if (savedDifficulty.equals("easy") || savedDifficulty.equals("normal") || savedDifficulty.equals("hard")) {
            data.difficulty = savedDifficulty;
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("CurrentNight", currentNight);
        tag.putLong("LastTriggeredDay", lastTriggeredDay);
        tag.putBoolean("Enabled", enabled);
        tag.putInt("SizeOverride", sizeOverride);
        tag.putString("Difficulty", difficulty);
        return tag;
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public void setCurrentNight(int currentNight) {
        this.currentNight = Math.max(0, currentNight);
        setDirty();
    }

    public int advanceNight() {
        currentNight++;
        setDirty();
        return currentNight;
    }

    public long getLastTriggeredDay() {
        return lastTriggeredDay;
    }

    public void setLastTriggeredDay(long lastTriggeredDay) {
        this.lastTriggeredDay = lastTriggeredDay;
        setDirty();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        setDirty();
    }

    public int getSizeOverride() {
        return sizeOverride;
    }

    public void setSizeOverride(int sizeOverride) {
        this.sizeOverride = Math.max(0, sizeOverride);
        setDirty();
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        if (difficulty.equals("easy") || difficulty.equals("normal") || difficulty.equals("hard")) {
            this.difficulty = difficulty;
            setDirty();
        }
    }

    public void resetProgress() {
        currentNight = 0;
        lastTriggeredDay = -1L;
        sizeOverride = 0;
        difficulty = "normal";
        setDirty();
    }
}
