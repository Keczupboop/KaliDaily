package net.kali.kaliDaily;

import net.kali.kaliDaily.CMD.DailyCMD;
import net.kali.kaliDaily.Configs.ConfigManager;
import net.kali.kaliDaily.Configs.Data.Placeholders.Placeholders;
import net.kali.kaliDaily.Configs.MessageManager;
import net.kali.kaliDaily.Database.DatabaseManager;
import net.kali.kaliDaily.Expansions.KaliMedalsExpansion;
import net.kali.kaliDaily.Expansions.PlaceholdersAPIExpansion;
import net.kali.kaliDaily.GUIs.GuiHolder;
import net.kali.kaliDaily.Managers.*;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class KaliDaily extends JavaPlugin {
    private Map<UUID, GuiHolder> inventories = new HashMap<>();

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private GuiManager guiManager;
    private RewardsManager rewardsManager;
    private PlayersManager playersManager;
    private MessageManager messageManager;
    private BossbarManager bossbarManager;
    private TaskManager taskManager;

    //Expansions
    private KaliMedalsExpansion kaliMedalsExpansion = null;

    //Other variables which i dont know where to put lol
    public static Placeholders placeholders;

    @Override
    public void onEnable() {
        messageManager = new MessageManager(this);
        configManager = new ConfigManager(this);
        databaseManager = new DatabaseManager(this);
        playersManager = new PlayersManager(this);
        bossbarManager = new BossbarManager(this);
        rewardsManager = new RewardsManager(this);
        guiManager = new GuiManager(this);
        taskManager = new TaskManager(this);

        reload();

        Bukkit.getPluginManager().registerEvents(new Listeners(this), this);
        registerCommands();
        registerExpansions();

        taskManager.scheduleDailyTask();
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    public void registerCommands() {
        PluginCommand cmd = getCommand("daily");

        DailyCMD dailyCMD = new DailyCMD(this);
        cmd.setExecutor(dailyCMD);
        cmd.setTabCompleter(dailyCMD);
    }

    public void registerExpansions() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholdersAPIExpansion(this).register();
            getLogger().info("Podłączono się do API PlaceholderAPI.");
        } else {
            getLogger().info("Nie znaleziono PlaceholderAPI na serwerze. Plugin nie będzie korzystał z PAPI.");
        }

        if (ConfigManager.getConfig().getBoolean("KaliMedals.enabled")) {
            if (getServer().getPluginManager().isPluginEnabled("KaliMedals")) {
                kaliMedalsExpansion = new KaliMedalsExpansion(this);
                kaliMedalsExpansion.hook();
            } else {
                getLogger().info("Nie znaleziono KaliMedals na serwerze. Plugin nie będzie korzystał z jego API.");
            }
        }
    }

    public void reload() {
        messageManager.reload();
        configManager.reload();
        databaseManager.reload();
        playersManager.reload();
        bossbarManager.reload();
        rewardsManager.reload();
        guiManager.reload();

        //Closing inventories
        for (Player p : Bukkit.getOnlinePlayers()) {
            Inventory topInventory = p.getOpenInventory().getTopInventory();

            if (topInventory.getHolder() instanceof GuiHolder) {
                p.closeInventory();
            }
        }
        inventories = new HashMap<>();

        if (kaliMedalsExpansion != null) {
            kaliMedalsExpansion.reload();
        }

        //Vars
        placeholders = configManager.getPlaceholders();
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }
    public ConfigManager getConfigManager() {
        return configManager;
    }
    public GuiManager getGuiManager() {
        return guiManager;
    }
    public RewardsManager getRewardsManager() {
        return rewardsManager;
    }
    public Map<UUID, GuiHolder> getInventories() {
        return inventories;
    }
    public PlayersManager getPlayersManager() {
        return playersManager;
    }
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    public BossbarManager getBossbarManager() {
        return bossbarManager;
    }
    public KaliMedalsExpansion getKaliMedalsExpansion() {
        return kaliMedalsExpansion;
    }
}
