package net.kali.kaliDaily.Configs.Data;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private final OfflinePlayer player;
    private String lastCollectionAt;
    private int streak;
    private int maxStreak;
    private int currentDay;

    public PlayerData(UUID uuid, String lastCollectionAt, int streak, int maxStreak, int currentDay) {
        this.uuid = uuid;
        this.player = Bukkit.getOfflinePlayer(uuid);
        this.lastCollectionAt = lastCollectionAt;
        this.streak = streak;
        this.maxStreak = maxStreak;
        this.currentDay = currentDay;
    }

    public boolean isCollectable() {
        if (lastCollectionAt == null || lastCollectionAt.isEmpty()) {
            return true;
        }

        LocalDateTime lastRewardTime = LocalDateTime.parse(this.lastCollectionAt);
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Europe/Warsaw"));
        long diff = ChronoUnit.DAYS.between(lastRewardTime.toLocalDate(), now.toLocalDate());

        return diff >= 1L;
    }

    public void collectReward(int day) {
        this.currentDay += 1;
        this.streak += 1;
        maxStreak = Math.max(maxStreak, streak);
    }

    public void lostStreak() {
        streak = 0;
        currentDay = 1;
        lastCollectionAt = null;
    }

    public void reset() {
        currentDay = 1;
    }

    public UUID getUuid() {
        return uuid;
    }
    public OfflinePlayer getPlayer() {
        return player;
    }
    public String getLastCollectionAt() {
        return lastCollectionAt;
    }
    public int getStreak() {
        return streak;
    }
    public int getMaxStreak() {
        return maxStreak;
    }
    public int getCurrentDay() {
        return currentDay;
    }

    public void setLastCollectionAt(String date) {
        this.lastCollectionAt = date;
    }
}
