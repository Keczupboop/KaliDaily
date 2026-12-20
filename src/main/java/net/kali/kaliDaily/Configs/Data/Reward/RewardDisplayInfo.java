package net.kali.kaliDaily.Configs.Data.Reward;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RewardDisplayInfo {
    public String displayName;

    public List<String> lore;

    public RewardDisplayInfo(String displayName, List<String> lore) {
        this.displayName = displayName;
        this.lore = lore;
    }

    public List<Component> formatLore(Player player, Map<String, List<String>> lores) {
        List<String> rewards = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : lores.entrySet()) {
            String perm = entry.getKey();
            if (perm == null) { //Default lore / dont need permission
                rewards.addAll(entry.getValue());
                continue;
            }

            if (!player.hasPermission(perm))
                continue;

            rewards.addAll(entry.getValue());
        }

        List<String> toFormat = new ArrayList<>();
        List<Component> formatted = new ArrayList<>();

        for (String line : lore) {
            if (line.contains("[rewards]")) {
                toFormat.addAll(rewards);
                continue;
            }

            if (line.contains("[timeUntilNextReward]")) {
                toFormat.add(PlaceholderAPI.setPlaceholders(player, line.replace("[timeUntilNextReward]", "%kalidaily_time_until_next_reward%")));
                continue;
            }

            toFormat.add(line);
        }

//        int rewardsIndex = toFormat.indexOf("[rewards]");
//        if (rewardsIndex != -1) {
//            toFormat.remove(rewardsIndex);
//            toFormat.addAll(rewardsIndex, rewards);
//        }
//
//        for (String line : lore) {
//            if (line.contains("[timeUntilNextReward]")) {
//                toFormat.add(timeUntilNextIndex, PlaceholderAPI.setPlaceholders(player, "%kalidaily_time_until_next_reward%"));
//            }
//        }
//
//        int timeUntilNextIndex = toFormat.indexOf("[timeUntilNextReward]");
//        if (timeUntilNextIndex != -1) {
//            toFormat.remove(timeUntilNextIndex);
//            toFormat.add(timeUntilNextIndex, PlaceholderAPI.setPlaceholders(player, "%kalidaily_time_until_next_reward%"));
//        }

        toFormat.forEach(l -> formatted.add(MiniMessage.miniMessage().deserialize(l).decoration(TextDecoration.ITALIC, false)));
        return formatted;
    }
}
