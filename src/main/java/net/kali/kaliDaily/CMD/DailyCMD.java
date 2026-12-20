package net.kali.kaliDaily.CMD;

import net.kali.kaliDaily.Configs.Data.PlayerData;
import net.kali.kaliDaily.KaliDaily;
import net.kali.kaliDaily.Managers.GuiManager;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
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
import java.util.UUID;

public class DailyCMD implements CommandExecutor, TabCompleter {
    private final KaliDaily plugin;
    private final PlayersManager playersManager;

    public DailyCMD(KaliDaily plugin) {
        this.plugin = plugin;
        this.playersManager = plugin.getPlayersManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            if (nonPlayerCommand(sender, args)) {
                return true;
            }

            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Debilu to dla graczy."));
            return true;
        }

        if (!player.hasPermission("kalidaily.use")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz permisji do tej komendy."));
            return true;
        }

        if (args.length < 1) {
            if (GuiManager.contains(player.getUniqueId())) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Poczekaj chwilę przed użyciem tej komendy."));
                return true;
            }

            playersManager.checkIfLostStreak(player);
            plugin.getGuiManager().openGUI(player);
            return true;
        }

        if (args.length < 2) {
            wrongUsage(sender);
            return true;
        }

        String arg1 = args[0];
        if (arg1.equalsIgnoreCase("help")) {
            help(sender);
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
        }
    }

    private boolean adm(CommandSender sender, String[] args) {
        if (!sender.hasPermission("kalidaily.adm")) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz permisji do tej komendy."));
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
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Gracz <yellow>" + arg3 + " <red>nie istnieje!"));
                return true;
            }

            plugin.getPlayersManager().put(target.getUniqueId(), new PlayerData(target.getUniqueId(), null, 0, 0 , 1));
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Zresetowano daily gracza <yellow>" + target.getName()));
            return true;
        }

        //Only player commands
        if (!(sender instanceof Player player)) {
            return false;
        }

        if (arg2.equalsIgnoreCase("skip")) {
            Player target = Bukkit.getPlayer(arg3);
            if (target == null) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Gracz <yellow>" + arg3 + " <red>nie istnieje!"));
                return true;
            }

            UUID uuid = player.getUniqueId();

            //Skipping day
            PlayerData data = PlayersManager.get(uuid);
            if (data == null) {
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ten gracz nie posiada jeszcze daty. Jeśli bardzo potrzebujesz pominięcia dnia dla niego napisz do mnie na dc."));
                return true;
            }

            data.setLastCollectionAt(LocalDateTime.now().minusDays(1).toString());
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Pominięto dzień dla gracza <yellow>" + target.getName()));
            return true;
        }

        wrongUsage(sender);
        return true;
    }

    //daily dev set lastCollectionAt 2
    private boolean dev(Player player, String[] args) {
        if (!player.hasPermission("kalidaily.adm")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz permisji do tej komendy."));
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
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Przeładowano plugin."));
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
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Źle użyta komenda. Zobacz listę komend: /daily help"));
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

        if (arg2.equalsIgnoreCase("reset") || arg2.equalsIgnoreCase("skip")) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                completions.add(onlinePlayer.getName());
            }
        }

        return completions;
    }
}
