package net.kali.kaliDaily.Managers;

import net.kali.kaliDaily.KaliDaily;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class TaskManager {
    private KaliDaily plugin;
    private PlayersManager playersManager;
    private BossbarManager bossbarManager;

    public TaskManager(KaliDaily plugin) {
        this.plugin = plugin;
        this.playersManager = plugin.getPlayersManager();
        this.bossbarManager = plugin.getBossbarManager();
    }

    private static final ZoneId ZONE = ZoneId.of("Europe/Warsaw");

    public void scheduleDailyTask() {
        ZonedDateTime now = ZonedDateTime.now(ZONE);

        ZonedDateTime nextMidnight = now
                .toLocalDate()
                .plusDays(1)
                .atStartOfDay(ZONE);

        long delayMillis = Duration.between(now, nextMidnight).toMillis();

        long delayTicks = Math.max(1, (delayMillis + 49) / 50);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                bossbarManager.updateBossbar(player);
            }

            scheduleDailyTask();
        }, delayTicks);
    }
}
