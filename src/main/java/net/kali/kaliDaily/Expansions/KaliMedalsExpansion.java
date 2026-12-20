package net.kali.kaliDaily.Expansions;

import net.kali.kaliDaily.Configs.ConfigManager;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.api.KaliMedalsAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.List;
import java.util.UUID;

public class KaliMedalsExpansion {
    private final KaliDaily plugin;
    private static KaliMedalsAPI kaliMedalsAPI;

    public KaliMedalsExpansion(KaliDaily plugin) {
        this.plugin = plugin;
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
    }

    public static void reassignMedal() {
        Medal medal = kaliMedalsAPI.getMedal(ConfigManager.getConfig().getString("KaliMedals.medal_ID"));

        //Removing medal if someone alr has it
        List<UUID> playersWithMedal = kaliMedalsAPI.getPlayersWithMedal(medal.id);
        UUID playerWithMedal = playersWithMedal.isEmpty() ? null : playersWithMedal.getFirst();
        if (playerWithMedal != null) {
            kaliMedalsAPI.removeMedal(
                    Bukkit.getOfflinePlayer(
                            playerWithMedal
                    ),
                    medal
            );
        }

        kaliMedalsAPI.addMedal(
                Bukkit.getOfflinePlayer(PlayersManager.getHighestStreak().getUuid()),
                medal
            );
    }

    public KaliMedalsAPI getAPI() {
        return kaliMedalsAPI;
    }
}
