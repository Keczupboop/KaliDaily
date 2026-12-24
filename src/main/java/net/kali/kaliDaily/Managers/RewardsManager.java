package net.kali.kaliDaily.Managers;

import net.kali.kaliDaily.Configs.ConfigManager;
import net.kali.kaliDaily.Configs.Data.PlayerData;
import net.kali.kaliDaily.Configs.Data.Reward.Reward;
import net.kali.kaliDaily.Configs.MessageManager;
import net.kali.kaliDaily.Expansions.KaliMedalsExpansion;
import net.kali.kaliDaily.KaliDaily;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class RewardsManager {
    private final KaliDaily plugin;

    private PlayersManager playersManager;
    private MessageManager messageManager;
    private BossbarManager bossbarManager;
    //Day (ID) -> Reward
    private Map<Integer, Reward> rewards = new LinkedHashMap<>();

    public RewardsManager(KaliDaily plugin) {
        this.plugin = plugin;
        this.messageManager = plugin.getMessageManager();
        this.bossbarManager = plugin.getBossbarManager();
    }

    public void reload() {
        playersManager = plugin.getPlayersManager();

        List<Reward> rewardList = plugin.getConfigManager().getRewards();

        //Reseting rewards
        rewards = new LinkedHashMap<>();
        //Sorting rewards
        rewardList.stream()
                .sorted(Comparator.comparingInt(e -> e.day))
                .forEach(e -> rewards.put(e.day, e));
    }

    public void claimReward(Player player, int day) {
        UUID uuid = player.getUniqueId();
        PlayerData data = PlayersManager.get(uuid);

        if (data == null) {
            return;
        }

        if (data.getCurrentDay() != day) {
            return;
        }

        if (!data.isCollectable()) {
            return;
        }

        Reward reward = rewards.get(day);
        if (reward == null) {
            throw new RuntimeException("Reward = NULL! (RewardsManager -> claimReward()) Wyślij mi to na dc!");
        }

        //Permission -> CMD
        Map<String, List<String>> cmds = reward.cmds;
        executeCmds(cmds, player);

        data.collectReward(day);
        data.setLastCollectionAt(LocalDateTime.now(ZoneId.of("Europe/Warsaw")).toString());

        messageManager.send(player, "claimed-reward", Map.of(
                "day", String.valueOf(day)
        ));

        if (data.getCurrentDay() > rewards.size()) {
            messageManager.send(player, "claimed-last-reward", null);
            data.reset();
        }

        playersManager.savePlayer(uuid);
        bossbarManager.updateBossbar(player);
        if (ConfigManager.getConfig().getBoolean("KaliMedals.enabled")) {
            KaliMedalsExpansion.reassignMedal();
        }
    }

    private void executeCmds(Map<String, List<String>> cmds, Player player) {
        ConsoleCommandSender sender = Bukkit.getConsoleSender();

        for (Map.Entry<String, List<String>> entry : cmds.entrySet()) {
            String permission = entry.getKey();
            List<String> commands = entry.getValue();

            if (player.hasPermission(permission)) {
                commands.forEach(c -> Bukkit.dispatchCommand(sender, formatCommand(c, player)));
            }
        }
    }

    private String formatCommand(String toFormat, Player player) {
        while (toFormat.contains("[") && toFormat.contains("]")) {
            if (toFormat.contains("[player]")) {
                toFormat = toFormat.replace("[player]", player.getName());
            }
            else {
                break;
            }
        }

        return toFormat;
    }

    public Map<Integer, Reward> getRewards() {
        return rewards;
    }
}
