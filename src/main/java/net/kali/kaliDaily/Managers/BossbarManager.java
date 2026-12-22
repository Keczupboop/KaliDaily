package net.kali.kaliDaily.Managers;

import net.kali.kaliDaily.Configs.ConfigManager;
import net.kali.kaliDaily.KaliDaily;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class BossbarManager {
    private KaliDaily plugin;
    private ConfigManager configManager;
    private PlayersManager playersManager;

    private BossBar bossBar;
    private final List<UUID> bossbars = new ArrayList<>();

    public BossbarManager(KaliDaily plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.playersManager = plugin.getPlayersManager();
    }

    public void reload() {
        BossBar updated = configManager.getRewardReminder();

        if (bossBar == null) {
            bossBar = updated;
            return;
        }

        this.bossBar
                .name(updated.name())
                .color(updated.color())
                .overlay(updated.overlay())
                .progress(updated.progress())
                .flags(updated.flags());
    }

    public void updateBossbar(Player player) {
        if (playersManager.checkIfLostStreak(player)) {
            remove(player);
        }

        if (PlayersManager.get(player.getUniqueId()).isCollectable()) {
            show(player);
        }
        else {
            remove(player);
        }
    }

    public void show(Player player) {
        UUID uuid = player.getUniqueId();
        if (bossbars.contains(uuid))
            return;

        player.showBossBar(bossBar);
        bossbars.add(uuid);
    }

    public void remove(Player player) {
        UUID uuid = player.getUniqueId();
        if (bossbars.contains(uuid)) {
            player.hideBossBar(bossBar);
            bossbars.remove(uuid);
        }
    }
}
