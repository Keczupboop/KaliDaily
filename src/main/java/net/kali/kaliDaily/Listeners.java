package net.kali.kaliDaily;

import net.kali.kaliDaily.GUIs.GuiHolder;
import net.kali.kaliDaily.GUIs.RewardsGUI;
import net.kali.kaliDaily.Managers.BossbarManager;
import net.kali.kaliDaily.Managers.PlayersManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class Listeners implements Listener {
    private final KaliDaily plugin;
    private final PlayersManager playersManager;
    private final BossbarManager bossbarManager;

    public Listeners(KaliDaily plugin) {
        this.plugin = plugin;
        this.playersManager = plugin.getPlayersManager();
        this.bossbarManager = plugin.getBossbarManager();
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID uuid = player.getUniqueId();
        Map<UUID, GuiHolder> inventories = plugin.getInventories();

        if (inventories.containsKey(uuid)) {
            if (event.getView().getTopInventory().getHolder() instanceof GuiHolder) {
                //Dodać PPM i LPM
                event.setCancelled(true);

                if (event.getClick().isLeftClick()) {
                    Consumer<Player> action = inventories.get(uuid).LPMactions.get(event.getRawSlot());

                    if (action != null) {
                        action.accept(player);
                    }
                }
                else if (event.getClick().isRightClick()) {
                    Consumer<Player> action = inventories.get(uuid).PPMactions.get(event.getRawSlot());

                    if (action != null) {
                        action.accept(player);
                    }
                }
            }
            else {
                inventories.remove(uuid);
            }
        }
        else if (event.getView().getTopInventory().getHolder() instanceof RewardsGUI gui) {
            event.setCancelled(true);
            int rawSlot = event.getRawSlot();
            if (rawSlot < 0 || rawSlot >= event.getView().getTopInventory().getSize()) {
                return;
            }

            gui.handleInvClick(rawSlot);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        playersManager.loadPlayer(player.getUniqueId()).thenAccept(data -> {
            bossbarManager.updateBossbar(player);
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        playersManager.remove(player.getUniqueId());
        bossbarManager.remove(player);
    }
}
