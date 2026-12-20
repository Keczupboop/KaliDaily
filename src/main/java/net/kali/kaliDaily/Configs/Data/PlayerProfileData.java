package net.kali.kaliDaily.Configs.Data;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kali.kaliDaily.Managers.PlayersManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class PlayerProfileData {
    public Material material;
    public String displayName;
    public List<String> lore = new ArrayList<>();

    public PlayerProfileData(Material material, String displayName, List<String> lore) {
        this.material = material;
        this.displayName = displayName;
        this.lore = lore;
    }

    public ItemStack getItem(Player player) {
        ItemStack item = ItemStack.of(material);
        if (material == Material.PLAYER_HEAD)
            item.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile(player.getPlayerProfile()));

        ItemMeta meta = item.getItemMeta();

        meta.displayName(formatDisplayName(player));
        meta.lore(formatLore(player));

        item.setItemMeta(meta);

        return item;
    }

    public Component formatDisplayName(Player player) {
        String toReturn = displayName;
        toReturn = toReturn.replace("[player]", player.getName());

        return MiniMessage.miniMessage().deserialize(toReturn).decoration(TextDecoration.ITALIC, false);
    }

    public List<Component> formatLore(Player player) {
        PlayerData data = PlayersManager.get(player.getUniqueId());
        if (data == null) {
            data = new PlayerData(player.getUniqueId(), null, 0, 0, 1);
        }

        List<Component> toReturn = new ArrayList<>();
        for (String line : lore) {
            line = PlaceholderAPI.setPlaceholders(player, line);
            //line = line.replace("[streak]", String.valueOf(data.getStreak()));

            toReturn.add(MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, false));
        }

        return toReturn;
    }
}
