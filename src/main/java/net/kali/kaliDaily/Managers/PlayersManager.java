package net.kali.kaliDaily.Managers;

import net.kali.kaliDaily.Configs.Data.PlayerData;
import net.kali.kaliDaily.Configs.MessageManager;
import net.kali.kaliDaily.Database.DatabaseManager;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Utils.DateUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class PlayersManager {
    private final KaliDaily plugin;
    private static final Map<UUID, PlayerData> players = new HashMap<>();

    private DatabaseManager databaseManager;
    private MessageManager messageManager;

    public PlayersManager(KaliDaily plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        this.databaseManager = plugin.getDatabaseManager();
        this.messageManager = plugin.getMessageManager();
        players.clear();

        for (Player p : Bukkit.getOnlinePlayers()) {
            this.loadPlayer(p.getUniqueId());
        }
    }

    public void savePlayer(UUID uuid) {
        PlayerData data = get(uuid);
        if (data == null) {
            data = new PlayerData(uuid, null, 0, 0, 1);
            put(uuid, data);
        }

        databaseManager.executeAsync(
                """
                INSERT INTO players (uuid, last_collection_at, streak, max_streak, current_day)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(uuid) DO UPDATE SET
                    last_collection_at = excluded.last_collection_at,
                    streak = excluded.streak,
                    max_streak = excluded.max_streak,
                    current_day = excluded.current_day
                """,
                uuid.toString(),
                data.getLastCollectionAt(),
                data.getStreak(),
                data.getMaxStreak(),
                data.getCurrentDay()
        );
    }

    public CompletableFuture<PlayerData> loadPlayer(UUID uuid) {
        CompletableFuture<PlayerData> future = new CompletableFuture<>();

        databaseManager.queryAsync(
                "SELECT uuid, last_collection_at, streak, max_streak, current_day FROM players WHERE uuid = ?",
                rs -> {
                    try {
                        PlayerData data = new PlayerData(
                                uuid,
                                rs.getString("last_collection_at"),
                                rs.getInt("streak"),
                                rs.getInt("max_streak"),
                                rs.getInt("current_day")
                        );
                        players.put(uuid, data);
                        future.complete(data);
                    } catch (Exception e) {
                        future.completeExceptionally(e);
                    }
                },
                uuid
        ).thenRun(() -> {
            if (!future.isDone()) {
                future.complete(null);
            }
        });

        return future;
    }

    public boolean checkIfLostStreak(Player player) {
        UUID uuid = player.getUniqueId();

        PlayerData data = get(uuid);
        if (data == null) {
            data = new PlayerData(uuid, null, 0, 0, 1);
            put(uuid, data);
            return false;
        }

        if (data.getLastCollectionAt() == null)
            return false;

        if (DateUtils.howManyDays(data.getLastCollectionAt()) >= 2) {
            messageManager.send(player, "lost-streak", Map.of(
                    "streak", String.valueOf(data.getStreak())
            ));
            data.lostStreak();
            savePlayer(uuid);
            return true;
        }
        return false;
    }

    public static PlayerData getHighestStreak() {
        Optional<PlayerData> bestPlayer = players.values().stream()
                .max(Comparator.comparingInt(PlayerData::getStreak));

        return bestPlayer.orElse(null);
    }

    public static PlayerData get(UUID uuid) {
        return players.getOrDefault(uuid, null);
    }

    public CompletableFuture<PlayerData> getOrLoad(UUID uuid) {
        CompletableFuture<PlayerData> future = new CompletableFuture<>();

        if (players.containsKey(uuid)) {
            future.complete(players.get(uuid));
            return future;
        }
        return loadPlayer(uuid);
    }

    public void put(UUID uuid, PlayerData data) {
        players.put(uuid, data);
    }

    public PlayerData remove(UUID uuid) {
        return players.remove(uuid);
    }
}
