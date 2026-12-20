package net.kali.kaliDaily.Configs.Data.Reward;

import net.kali.kaliDaily.Configs.Data.RewardState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class RewardItem {
    public RewardDisplayInfo unavailableInfo;
    public RewardDisplayInfo collectableInfo;
    public RewardDisplayInfo collectedInfo;
    public RewardDisplayInfo nextInfo;

    public Material unavailableMaterial;
    public Material collectableMaterial;
    public Material collectedMaterial;

    public int day;
    public Map<String, List<String>> lores;

    public RewardItem(RewardDisplayInfo unavailableInfo, RewardDisplayInfo collectableInfo, RewardDisplayInfo collectedInfo, RewardDisplayInfo nextInfo,
                      Material unavailableMaterial, Material collectableMaterial, Material collectedMaterial,
                      int day, Map<String, List<String>> lores) {
        this.unavailableInfo = unavailableInfo;
        this.collectableInfo = collectableInfo;
        this.collectedInfo = collectedInfo;
        this.nextInfo = nextInfo;

        this.unavailableMaterial = unavailableMaterial;
        this.collectableMaterial = collectableMaterial;
        this.collectedMaterial = collectedMaterial;

        this.day = day;
        this.lores = lores;
    }

    public ItemStack getItem(RewardState state, Player player) {
        Material material;
        if (state == RewardState.UNAVAILABLE || state == RewardState.NEXT)
            material = this.unavailableMaterial;
        else if (state == RewardState.COLLECTABLE)
            material = this.collectableMaterial;
        else
            material = collectedMaterial;

        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();
//
//        List<Component> lore = new ArrayList<>();
//        this.lore.forEach(l -> lore.add(MiniMessage.miniMessage().deserialize(l).decoration(TextDecoration.ITALIC, false)));
//
//        if (state == RewardState.NEXT)
//            lore.add(MiniMessage.miniMessage().deserialize(PlaceholderAPI.setPlaceholders(player, "6767 %kalidaily_time_until_next_reward%")).decoration(TextDecoration.ITALIC, false));

        meta.lore(formatLore(state, player));
        meta.displayName(formatDisplayName(state));

        item.setItemMeta(meta);

        return item;
    }

    private List<Component> formatLore(RewardState state, Player player) {
        switch (state) {
            case RewardState.UNAVAILABLE -> {
                return unavailableInfo.formatLore(player, lores);
            }
            case RewardState.COLLECTABLE -> {
                return collectableInfo.formatLore(player, lores);
            }
            case RewardState.COLLECTED -> {
                return collectedInfo.formatLore(player, lores);
            }
            case RewardState.NEXT -> {
                return nextInfo.formatLore(player, lores);
            }
            case null, default -> {
                return null;
            }
        }
    }

    private Component formatDisplayName(RewardState state) {
        String toFormat;

        switch (state) {
            case RewardState.UNAVAILABLE ->
                    toFormat = unavailableInfo.displayName;
            case RewardState.COLLECTABLE ->
                    toFormat = collectableInfo.displayName;
            case RewardState.COLLECTED ->
                    toFormat = collectedInfo.displayName;
            case RewardState.NEXT ->
                    toFormat = nextInfo.displayName;
            case null, default -> {
                return null;
            }
        }

        toFormat = toFormat.replace("[day]", String.valueOf(day));

        return MiniMessage.miniMessage().deserialize(toFormat).decoration(TextDecoration.ITALIC, false);
    }
}
