package net.kali.kaliDaily.Configs.Data;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class InfoSign {
    public Material material;
    public Component displayName;
    public List<Component> lore;

    public InfoSign(Material material, Component displayName, List<Component> lore) {
        this.material = material;
        this.displayName = displayName;
        this.lore = lore;
    }

    public ItemStack getItem() {
        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();
        meta.displayName(displayName);
        meta.lore(lore);

        item.setItemMeta(meta);
        return item;
    }
}
