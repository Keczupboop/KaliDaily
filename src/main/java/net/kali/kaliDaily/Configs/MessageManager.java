package net.kali.kaliDaily.Configs;

import net.kali.kaliDaily.KaliDaily;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class MessageManager {
    private final KaliDaily plugin;
    private File file;
    private FileConfiguration config;

    public MessageManager(KaliDaily plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public String getRaw(String path) {
        String fixedPath = "messages." + path;
        if (!config.contains(fixedPath)) {
            return "<red>Nie znaleziono wiadomości " + fixedPath;
        }

        if (config.isList(fixedPath)) {
            List<String> msgs = config.getStringList(fixedPath);
            if (msgs.isEmpty()) {
                msgs.add("<red>Nie znaleziono wiadomości " + fixedPath);
            }
            return String.join("<newline>", msgs);
        }
        return config.getString(fixedPath);
    }

    public String get(String path, Map<String, String> placeholders) {
        String prefix = config.getString("prefix", "");
        String msg = getRaw(path).replace("{prefix}", prefix);

        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                msg = msg.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }

        return msg;
    }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        String text = get(path, placeholders);
        if (text.isBlank()) return;
        sender.sendMessage(MiniMessage.miniMessage().deserialize(text));
    }
}
