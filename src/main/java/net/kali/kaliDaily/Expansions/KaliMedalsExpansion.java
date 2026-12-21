package net.kali.kaliDaily.Expansions;

import net.kali.kaliDaily.Configs.ConfigManager;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.api.KaliMedalsAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.List;
import java.util.UUID;

public class KaliMedalsExpansion {
    //Config
    public static String medalID;
    public static boolean visual;

    private static KaliDaily plugin;
    private static KaliMedalsAPI kaliMedalsAPI;

    public KaliMedalsExpansion(KaliDaily plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        medalID = ConfigManager.getConfig().getString("KaliMedals.medal_ID");
        visual = ConfigManager.getConfig().getBoolean("KaliMedals.visual");
    }

    public void hook() {

        RegisteredServiceProvider<KaliMedalsAPI> registration =
                plugin.getServer()
                        .getServicesManager()
                        .getRegistration(KaliMedalsAPI.class);

        if (registration == null) {
            plugin.getLogger().warning("KaliMedal API niedostępne!");
            return;
        }

        kaliMedalsAPI = registration.getProvider();
        plugin.getLogger().info("Podłączono się do API KaliMedals.");
    }

    public static void reassignMedal() {
        Medal medal = kaliMedalsAPI.getMedal(medalID);

        kaliMedalsAPI.getPlayersWithMedal(medal.id).thenAccept(playersWithMedal -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                UUID uuidWithMedal = playersWithMedal.isEmpty() ? null : playersWithMedal.getFirst();
                OfflinePlayer topPlayer = Bukkit.getOfflinePlayer(PlayersManager.getHighestStreak().getUuid());

                if (uuidWithMedal != null) {
                    if (uuidWithMedal.equals(topPlayer.getUniqueId()))
                        return;

                    //Removing medal if someone alr has it
                    OfflinePlayer playerWithMedal = Bukkit.getOfflinePlayer(uuidWithMedal);
                    kaliMedalsAPI.removeMedal(
                            playerWithMedal,
                            medal
                    );
                }

                kaliMedalsAPI.addMedal(
                        topPlayer,
                        medal,
                        visual
                );
            });
        });
    }

    public KaliMedalsAPI getAPI() {
        return kaliMedalsAPI;
    }
}
