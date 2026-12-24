package net.kali.kaliDaily.CMD;

import net.kali.kaliDaily.Configs.Data.PlayerData;
import net.kali.kaliDaily.Configs.MessageManager;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Managers.BossbarManager;
import net.kali.kaliDaily.Managers.GuiManager;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kali.kaliDaily.Utils.DateUtils;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DailyCMD implements CommandExecutor, TabCompleter {
    private final KaliDaily plugin;
    private final PlayersManager playersManager;
    private MessageManager messageManager;
    private BossbarManager bossbarManager;

    public DailyCMD(KaliDaily plugin) {
        this.plugin = plugin;
        this.playersManager = plugin.getPlayersManager();
        this.messageManager = plugin.getMessageManager();
        this.bossbarManager = plugin.getBossbarManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            if (nonPlayerCommand(sender, args)) {
                return true;
            }

            messageManager.send(sender, "player-only", null);
            return true;
        }

        if (!player.hasPermission("kalidaily.use")) {
            messageManager.send(sender, "no-permission", null);
            return true;
        }

        if (args.length < 1) {
            if (GuiManager.contains(player.getUniqueId())) {
                messageManager.send(sender, "cmd-cooldown", null);
                return true;
            }

            playersManager.checkIfLostStreak(player);
            plugin.getGuiManager().openGUI(player);
            return true;
        }

        String arg1 = args[0];

        if (arg1.equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }

        if (args.length < 2) {
            wrongUsage(sender);
            return true;
        }

        if (arg1.equalsIgnoreCase("admin")) {
            return adm(sender, args);
        }

        if (arg1.equalsIgnoreCase("dev")) {
            return dev(player, args);
        }

        wrongUsage(sender);
        return true;
    }

    private void help(CommandSender sender) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(
                "<blue><b>Komendy:</b></blue>"));

        sender.sendMessage(MiniMessage.miniMessage().deserialize(
                "\u2003/daily <gray>- Otwiera GUI codziennych nagród"));

        if (sender.hasPermission("kalidaily.adm")) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "<red><b>Admin:</b></red>"));

            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/daily admin reload <gray>- Przeładowuje plugin"));
            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/daily admin reset {gracz} <gray>- Resetuje streak oraz dzień graczowi {gracz}"));
            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/daily admin skip {gracz} <gray>- Pomija jeden dzień graczowi {gracz}"));
            sender.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/daily admin info {gracz} <gray>- Podaje informacje o graczu {gracz}"));
        }
    }

    private boolean adm(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kalidaily.adm")) {
            messageManager.send(sender, "no-permission", null);
            return true;
        }

        if (args.length < 2) {
            wrongUsage(sender);
            return true;
        }

        //2 args cmd
        String arg2 = args[1];
        if (arg2.equalsIgnoreCase("reload")) {
            return reload(sender);
        }

        //3 args cmds
        if (args.length < 3) {
            wrongUsage(sender);
            return true;
        }
        String arg3 = args[2];
        if (arg2.equalsIgnoreCase("reset")) {
            Player target = Bukkit.getPlayer(arg3);
            if (target == null) {
                messageManager.send(sender, "player-not-found", Map.of(
                        "player_name", arg3
                ));
                return true;
            }

            plugin.getPlayersManager().put(target.getUniqueId(), new PlayerData(target.getUniqueId(), null, 0, 0 , 1));
            messageManager.send(sender, "daily-reset", Map.of(
                    "player_name", arg3
            ));
            bossbarManager.updateBossbar(target);
            return true;
        }

        //Only player commands
        if (!(sender instanceof Player player)) {
            return false;
        }

        if (arg2.equalsIgnoreCase("skip")) {
            Player target = Bukkit.getPlayer(arg3);
            if (target == null) {
                messageManager.send(sender, "player-not-found", Map.of(
                        "player_name", arg3
                ));
                return true;
            }

            UUID uuid = target.getUniqueId();

            //Skipping day
            PlayerData data = PlayersManager.get(uuid);
            if (data == null) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ten gracz nie posiada jeszcze daty. Jeśli bardzo potrzebujesz pominięcia dnia dla niego napisz do mnie na dc."));
                return true;
            }

            data.setLastCollectionAt(LocalDateTime.now(DateUtils.polishTimeZone).minusDays(1).toString());
            messageManager.send(sender, "day-skipped", Map.of(
                    "player_name", target.getName()
            ));
            bossbarManager.updateBossbar(target);
            return true;
        }

        if (arg2.equalsIgnoreCase("info")) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(arg3);
            if (!target.hasPlayedBefore()) {
                messageManager.send(sender, "player-not-found", Map.of(
                        "player_name", arg3
                ));
                return true;
            }

            UUID uuid = target.getUniqueId();

            //Info
            playersManager.getOrLoad(uuid).thenAccept(data -> {
               Bukkit.getScheduler().runTask(plugin, () -> {
                  if (data == null) {
                      messageManager.send(sender, "adm-info-no-data", Map.of(
                              "player_name", target.getName()
                      ));
                      return;
                  }

                  String date = data.getLastCollectionAt();
                  if (date == null) {
                      date = "null (nigdy)";
                  }
                  else {
                      date = DateUtils.formatLastCollectionAt(date);
                  }

                  messageManager.send(sender, "adm-info", Map.of(
                           "player_name", target.getName(),
                           "uuid", data.getUuid().toString(),
                           "last_collection_at", date,
                           "streak", String.valueOf(data.getStreak()),
                           "max_streak", String.valueOf(data.getMaxStreak()),
                           "current_day", String.valueOf(data.getCurrentDay())
                  ));

                  //Freeing memory
                   if (!target.isOnline())
                    playersManager.remove(uuid);
               });
            });
            return true;
        }

        wrongUsage(sender);
        return true;
    }

    //daily dev set lastCollectionAt 2
    private boolean dev(Player player, String[] args) {
        if (!player.hasPermission("kalidaily.adm")) {
            messageManager.send(player, "no-permission", null);
            return true;
        }

        if (args.length < 4) {
            wrongUsage(player);
            return true;
        }

        String arg2 = args[1];
        String arg3 = args[2];
        String arg4 = args[3];

        if (arg2.equalsIgnoreCase("set")) {
            PlayerData data = PlayersManager.get(player.getUniqueId());
            if (data == null) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ten gracz nie posiada jeszcze daty. Jeśli bardzo potrzebujesz pominięcia dnia dla niego napisz do mnie na dc."));
                return true;
            }

            if (arg3.equalsIgnoreCase("lastCollectionAt")) {
                data.setLastCollectionAt(arg4);
                return true;
            }
        }

        wrongUsage(player);
        return true;
    }

    private boolean reload(CommandSender sender) {
        plugin.reload();
        messageManager.send(sender, "plugin-reloaded", null);
        return true;
    }

    private boolean nonPlayerCommand(CommandSender sender, String[] args) {
        if (args.length < 1) {
            wrongUsage(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("admin")) {
            return adm(sender, args);
        }

        return false;
    }

    private void wrongUsage(CommandSender sender) {
        messageManager.send(sender, "wrong-usage", null);
    }


    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission("kalidaily.adm")) {
                completions.add("admin");
            }
            if (sender.hasPermission("kalidaily.use")) {
                completions.add("help");
            }
        }
        else if (args.length == 2) {
            if (sender.hasPermission("kalidaily.adm")) {
                if (args[0].equalsIgnoreCase("admin")) {
                    completions.add("reset");
                    completions.add("reload");
                    completions.add("skip");
                    completions.add("info");
                }
            }
        }
        else if (args.length == 3) {
            if (sender.hasPermission("kalidaily.adm") && args[0].equalsIgnoreCase("admin")) {
                completions.addAll(admCompletions(args));
            }
        }

        return completions;
    }

    private List<String> admCompletions(String[] args) {
        List<String> completions = new ArrayList<>();
        String arg2 = args[1];

        if (arg2.equalsIgnoreCase("reset") ||
                arg2.equalsIgnoreCase("skip") ||
                arg2.equalsIgnoreCase("info")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                completions.add(onlinePlayer.getName());
            }
        }

        return completions;
    }
}
