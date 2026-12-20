package net.kali.kaliDaily.Managers;

import com.destroystokyo.paper.profile.PlayerProfile;
import net.kali.kaliDaily.Configs.Data.*;
import net.kali.kaliDaily.Configs.Data.Reward.Reward;
import net.kali.kaliDaily.GUIs.GuiHolder;
import net.kali.kaliDaily.GUIs.RewardsGUI;
import net.kali.kaliDaily.KaliDaily;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerTextures;

import java.net.URL;
import java.util.*;
import java.util.function.Consumer;

public class GuiManager {
    private final KaliDaily plugin;

    private Map<Integer, Reward> rewards;

    private static final Map<UUID, RewardsGUI> guis = new HashMap<>();

    private GuiInfo guiInfo;
    private GuiHolder guiTemplate;
    private PlayerProfileData playerProfileData;

    private ItemStack nextPage;
    private ItemStack prevPage;

    private PlayersManager playersManager;

    public GuiManager(KaliDaily plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        playersManager = plugin.getPlayersManager();

        rewards = plugin.getRewardsManager().getRewards();

        guiInfo = plugin.getConfigManager().getGuiInfo();
        guiTemplate = makeTemplate();
        playerProfileData = plugin.getConfigManager().getPlayerProfileData();

        nextPage = makeHead(
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWEyNmU1ZmYxODY3NzhlZWU2ZGJmOThhMTUwNzQzODRjMzIxMWQxNmJlMGYyOTQ2MGJiZDk2NGFlZmYifX19",
                MiniMessage.miniMessage().deserialize("<gray>[→]</gray> <#FFD27F>Następna strona</#FFD27F>").
                        decoration(TextDecoration.ITALIC, false),
                new ArrayList<>());
        prevPage = makeHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTg5ZGQ3YWY0YzgwM2I1Mjg3YzQzMzcwN2M3YzQzN2NjMjhkNTIxYmI2ODJjNDdhNGQzZDVkMmE0OGFmYTYifX19",
                MiniMessage.miniMessage().deserialize("<gray>[←]</gray> <#FFD27F>Poprzednia strona</#FFD27F>").
                        decoration(TextDecoration.ITALIC, false),
                new ArrayList<>());
    }

    public void openGUI(Player player) {
        UUID uuid = player.getUniqueId();
        //It cant be null, bc only place where I use this fn is in DailyCMD and I check if it is null one line before
        PlayerData data = PlayersManager.get(uuid);

        guis.put(uuid, new RewardsGUI(plugin, player, data, guiInfo, playerProfileData, guiTemplate.getInventory(), rewards, nextPage, prevPage));
    }

    public void closeGUI(Player player) {
        UUID uuid = player.getUniqueId();

        RewardsGUI gui = guis.remove(uuid);
        gui.close();
    }

    private GuiHolder makeTemplate() {
        Map<Integer, ItemStack> items = new HashMap<>();
        Map<Integer, Consumer<Player>> LPMactions = new HashMap<>();
        Map<Integer, Consumer<Player>> PPMactions = new HashMap<>();

        //======================//
        //        FILLERS       //
        //======================//
        ItemStack fillerItem = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.empty(), new ArrayList<>());

        for (int slot : guiInfo.fillerSlots) {
            items.put(slot, fillerItem);
        }

        //======================//
        //       INFO SIGN      //
        //======================//
        items.put(guiInfo.infoSignSlot, guiInfo.infoSign.getItem());

        return makeInvHolder(items, LPMactions, PPMactions,45, MiniMessage.miniMessage().deserialize("<red>Nie powinnieneś tego widzieć"));
    }

    public GuiHolder makeInvHolder(Map<Integer, ItemStack> items, Map<Integer, Consumer<Player>> LPMactions, Map<Integer, Consumer<Player>> PPMactions, int size, Component title) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(), size, title);

        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            inv.setItem(entry.getKey(), entry.getValue());
        }

        GuiHolder holder = new GuiHolder();
        holder.setActions(LPMactions, PPMactions);
        holder.setInventory(inv);

        return holder;
    }

    private ItemStack makeItem(Material material,Component displayName, List<Component> lore) {
        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();
        meta.lore(lore);
        meta.displayName(displayName);

        item.setItemMeta(meta);

        return item;
    }

    public static ItemStack makeHead(String texture, Component displayName, List<Component> lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        try {
            PlayerProfile profile = Bukkit.createProfile(UUID.nameUUIDFromBytes(texture.getBytes()), "");
            PlayerTextures textures = profile.getTextures();

            String decodedTextureJson = new String(Base64.getDecoder().decode(texture));
            String decodedTextureUrl = decodedTextureJson.substring(28, decodedTextureJson.length() - 4);
            textures.setSkin(new URL(decodedTextureUrl));
            profile.setTextures(textures);
            meta.setPlayerProfile(profile);
        } catch (Exception e) {
            e.printStackTrace();
        }

        meta.lore(lore);
        meta.displayName(displayName);

        head.setItemMeta(meta);

        return head;
    }

    public static boolean contains(UUID uuid) {
        return guis.containsKey(uuid);
    }
}
