package net.kali.kaliDaily.Expansions;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kali.kaliDaily.Configs.Data.PlayerData;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kali.kaliDaily.Utils.DateUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlaceholdersAPIExpansion extends PlaceholderExpansion {
    private final KaliDaily plugin;

    public PlaceholdersAPIExpansion(KaliDaily plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "kalidaily";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Kali_Jesc";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        PlayerData data = PlayersManager.get(player.getUniqueId());
        if (data == null) {
            return "";
        }

        String toReturn = null;
        if (params.equalsIgnoreCase("time_until_next_reward")) {
            toReturn = timeUntilNextFormatted(data);
        }
        else if (params.equalsIgnoreCase("streak")) {
            toReturn = String.valueOf(data.getStreak());
        }
        else if (params.equalsIgnoreCase("maxstreak")) {
            toReturn = String.valueOf(data.getMaxStreak());
        }

        return toReturn;
    }

    private String timeUntilNextFormatted(PlayerData data) {
        return data.isCollectable() ? "true" : DateUtils.formatDuration(DateUtils.timeUntilMidnight());
    }
}
