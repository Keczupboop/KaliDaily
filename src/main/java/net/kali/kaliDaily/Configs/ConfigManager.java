package net.kali.kaliDaily.Configs;

import net.kali.kaliDaily.Configs.Data.*;
import net.kali.kaliDaily.Configs.Data.Placeholders.Placeholders;
import net.kali.kaliDaily.Configs.Data.Placeholders.TimeUntilNextReward;
import net.kali.kaliDaily.Configs.Data.Reward.Reward;
import net.kali.kaliDaily.Configs.Data.Reward.RewardDisplayInfo;
import net.kali.kaliDaily.Configs.Data.Reward.RewardItem;
import net.kali.kaliDaily.KaliDaily;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class ConfigManager {
    private final KaliDaily plugin;
    private static FileConfiguration config;

    private File rewardsFile;
    private FileConfiguration rewardsConfig;


    public ConfigManager(KaliDaily plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        config = plugin.getConfig();

        //Rewards
        rewardsFile = new File(plugin.getDataFolder(), "rewards.yml");

        if (!rewardsFile.exists()) {
            plugin.saveResource("rewards.yml", false);
        }

        rewardsConfig = YamlConfiguration.loadConfiguration(rewardsFile);
    }

    public GuiInfo getGuiInfo() {
        ConfigurationSection guiSection = config.getConfigurationSection("GUI");

        GuiInfo guiInfo = new GuiInfo(
                MiniMessage.miniMessage().deserialize(guiSection.getString("title")),
                getInfoSign("GUI")
        );
        guiInfo.format(guiSection.getStringList("structure").toArray(new String[0]));

        return guiInfo;
    }

    public PlayerProfileData getPlayerProfileData() {
        ConfigurationSection playerProfileSection = config.getConfigurationSection("GUI").getConfigurationSection("player-profile");

        return new PlayerProfileData(
                Material.valueOf(playerProfileSection.getString("material")),
                playerProfileSection.getString("display-name"),
                playerProfileSection.getStringList("lore"));
    }

    private RewardDisplayInfo getRewardDisplayInfo(String which) {
        ConfigurationSection rewardDisplaySection = rewardsConfig.getConfigurationSection("global")
                .getConfigurationSection("rewards-display")
                .getConfigurationSection(which);

        return new RewardDisplayInfo(rewardDisplaySection.getString("display-name"), rewardDisplaySection.getStringList("lore"));
    }

    public List<Reward> getRewards() {
        List<Reward> rewards = new ArrayList<>();

        ConfigurationSection rewardsSection = rewardsConfig.getConfigurationSection("rewards");

        //Infos
        RewardDisplayInfo unavailableInfo = getRewardDisplayInfo("unavailable");
        RewardDisplayInfo collectableInfo = getRewardDisplayInfo("collectable");
        RewardDisplayInfo collectedInfo = getRewardDisplayInfo("collected");
        RewardDisplayInfo nextInfo = getRewardDisplayInfo("next");

        //Settings
        String loreIndentBeforeCheck = rewardsConfig.getString("global.lore-indent");
        String loreIndent = loreIndentBeforeCheck == null ? "" : loreIndentBeforeCheck;

        for (String key : rewardsSection.getKeys(false)) {
            ConfigurationSection currentRewardSection = rewardsSection.getConfigurationSection(key);
            ConfigurationSection materialsSection = currentRewardSection.getConfigurationSection("materials");
            ConfigurationSection cmdSection = currentRewardSection.getConfigurationSection("claim-commands");
            ConfigurationSection loreSection = currentRewardSection.getConfigurationSection("lore");

            //Perm -> CMD
            Map<String, List<String>> cmds = new HashMap<>();
            cmdSection.getKeys(false).forEach(perm -> {
                List<String> toPut = new ArrayList<>();
                toPut.addAll(cmdSection.getStringList(perm));

                //Parsing multiple permissions separated by ,
                if (perm.contains(",")) {
                    String[] perms = perm.split(",");

                    for (String permission : perms) {
                        permission = permission.replace("_", ".").trim();

                        cmds.put(permission, toPut);
                    }
                }
                else {
                    cmds.put(perm.replace("_", ".").trim(), toPut);
                }
            });

            Map<String, List<String>> lores = new HashMap<>();
            loreSection.getKeys(false).forEach(perm -> {
                List<String> toPut = new ArrayList<>();
                loreSection.getStringList(perm).forEach(l -> {
                    if (l.contains("[indent]"))
                        l = l.replace("[indent]", loreIndent);

                    toPut.add(l);
                });

                //Parsing multiple permissions separated by ,
                if (perm.contains(",")) {
                    String[] perms = perm.split(",");

                    for (String permission : perms) {
                        permission = permission.replace("_", ".").trim();

                        lores.put(permission, toPut);
                    }
                }
                else {
                    lores.put(perm.replace("_", ".").trim(), toPut);
                }
            });

            int day = Integer.parseInt(key);
            Reward reward = new Reward(
                    day,
                    cmds,
                    new RewardItem(
                            unavailableInfo,
                            collectableInfo,
                            collectedInfo,
                            nextInfo,

                            Material.getMaterial(materialsSection.getString("unavailable")),
                            Material.getMaterial(materialsSection.getString("collectable")),
                            Material.getMaterial(materialsSection.getString("collected")),

                            day,
                            lores
                    )
            );

            rewards.add(reward);
        }

        return rewards;
    }

    public Placeholders getPlaceholders() {
        ConfigurationSection placeholdersSection = config.getConfigurationSection("placeholders");
        ConfigurationSection timeUntilNextRewardSection = placeholdersSection.getConfigurationSection("timeUntilNextReward");

        Placeholders placeholders = new Placeholders(
                new TimeUntilNextReward(
                    timeUntilNextRewardSection.getString("hours"),
                    timeUntilNextRewardSection.getString("minutes"),
                    timeUntilNextRewardSection.getString("seconds")
                )
        );

        return placeholders;
    }

    public BossBar getRewardReminder() {
        ConfigurationSection reminderSection = config.getConfigurationSection("reward-reminder");

        return BossBar.bossBar(
            MiniMessage.miniMessage().deserialize(reminderSection.getString("title")),
            (float) reminderSection.getDouble("progress"),
            BossBar.Color.valueOf(reminderSection.getString("color")),
            BossBar.Overlay.valueOf(reminderSection.getString("overlay"))
        );
    }

    public InfoSign getInfoSign(String path) {
        ConfigurationSection signSection = config.getConfigurationSection(path).getConfigurationSection("info-sign");

        List<Component> lore = new ArrayList<>();
        signSection.getStringList("lore").forEach(l -> lore.add(MiniMessage.miniMessage().deserialize(l).decoration(TextDecoration.ITALIC, false)));
        return new InfoSign(Material.valueOf(signSection.getString("material")),
                MiniMessage.miniMessage().deserialize(signSection.getString("display-name")).decoration(TextDecoration.ITALIC, false),
                lore);
    }

    public static FileConfiguration getConfig() {
        return config;
    }
}
