package net.kali.kaliDaily.GUIs;

import net.kali.kaliDaily.Configs.Data.*;
import net.kali.kaliDaily.Configs.Data.Reward.Reward;
import net.kali.kaliDaily.KaliDaily;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RewardsGUI implements InventoryHolder {
    private final KaliDaily plugin;

    private final Player player;
    private PlayerData data;

    private Inventory inventory;

    private int currentPage;

    private GuiInfo guiInfo;
    private PlayerProfileData playerProfileData;
    private Inventory guiTemplate;
    private List<Integer> rewardSlots;

    private Map<Integer, Reward> rewards;

    private ItemStack nextPage;
    private ItemStack prevPage;

    private final AtomicInteger taskId = new AtomicInteger(-1);
    private Map<Integer, Integer> rewardDay = new HashMap<>();

    public RewardsGUI(KaliDaily plugin, Player player, PlayerData data,
                      GuiInfo guiInfo, PlayerProfileData playerProfileData, Inventory guiTemplate,
                      Map<Integer, Reward> rewards, ItemStack nextPage, ItemStack prevPage) {
        this.plugin = plugin;
        this.player = player;
        this.data = data;
        this.rewards = rewards;

        this.guiInfo = guiInfo;
        this.playerProfileData = playerProfileData;
        this.guiTemplate = guiTemplate;
        this.rewardSlots = guiInfo.rewardSlots;

        this.nextPage = nextPage;
        this.prevPage = prevPage;

        //Opening GUI
        inventory = Bukkit.createInventory(this, 45, guiInfo.title);
        inventory.setContents(guiTemplate.getContents());

        player.openInventory(inventory);
        render();
        scheduleRefresh();
    }

    public void close() {
        int id = this.taskId.getAndSet(-1);
        if (id >= 0) {
            try {
                Bukkit.getScheduler().cancelTask(id);
            } catch (Exception e) {
            }
        }

        for (HumanEntity viewer : List.copyOf(inventory.getViewers())) {
            if (viewer instanceof Player p) {
                p.closeInventory();
            }
        }
    }

    private void scheduleRefresh() {
        this.taskId.set(Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            if (this.inventory.getViewers().isEmpty()) {
                plugin.getGuiManager().closeGUI(player);
            } else {
                if (data != null) {
                    this.render();
                }
            }
        }, 20L, 20L));
    }

    private void render() {
        int pageSize = rewardSlots.size();
        int start = currentPage * pageSize;

        for (int i = 0; i < pageSize; i++) {
            int slot = rewardSlots.get(i);
            int rewardIndex = start + i;

            if (rewardIndex < rewards.size()) {
                Reward reward = rewards.get(rewardIndex + 1); //Getting reward by day so index + 1 to get day
                RewardState state = getRewardState(reward); //Getting state

                setIfChanged(slot, reward.rewardItem.getItem(state, player)); //Setting item in GUI
                rewardDay.put(slot, reward.day); //Putting slot -> day so that I can collect this day in the inventory click handling fn
            }
            else {
                setIfChanged(slot, null);
                rewardDay.remove(slot);
            }
        }

        //Player profile
        setIfChanged(guiInfo.playerProfileSlot, playerProfileData.getItem(player));

        //Pages
        int nextPageSlot = guiInfo.nextPageSlot;
        int prevPageSlot = guiInfo.prevPageSlot;

        if (currentPage < maxPage()) {
            setIfChanged(nextPageSlot, nextPage);
        }
        else {
            setIfChanged(nextPageSlot, guiTemplate.getItem(nextPageSlot));
        }

        if (currentPage > 0) {
            setIfChanged(prevPageSlot, prevPage);
        }
        else {
            setIfChanged(prevPageSlot, guiTemplate.getItem(prevPageSlot));
        }
    }

    private void setIfChanged(int slot, ItemStack next) {
        ItemStack current = inventory.getItem(slot);
        if (!Objects.equals(current, next)) {
            inventory.setItem(slot, next);
        }
    }

    public void handleInvClick(int rawSlot) {
        int day = rewardDay.getOrDefault(rawSlot, -1);
        if (day != -1) {
            plugin.getRewardsManager().claimReward(player, day);
            render();
            return;
        }

        if (rawSlot == guiInfo.nextPageSlot) {
            if (!(maxPage() > currentPage)) {
                return;
            }

            currentPage += 1;
            render();
        }
        else if (rawSlot == guiInfo.prevPageSlot) {
            if (!(currentPage > 0)) {
                return;
            }

            currentPage -= 1;
            render();
        }
    }

    private @NotNull RewardState getRewardState(Reward reward) {
        RewardState state = RewardState.UNAVAILABLE;

        if (data.getCurrentDay() > reward.day) { //If this reward's day is smaller than current day then it is collected
            state = RewardState.COLLECTED;
        }
        else if (data.getCurrentDay() == reward.day) { //If this reward's day is equal to current day it means that this reward is next to collect
            if (data.isCollectable()) //If this reward can be collected then item is collectable otherwise it stays as unavailable
                state = RewardState.COLLECTABLE;
            else
                state = RewardState.NEXT; //Otherwise it is next reward
        }

        return state;
    }

    private int maxPage() {
        int pageSize = this.rewardSlots.size();
        return pageSize != 0 && !this.rewards.isEmpty() ? Math.max(0, (this.rewards.size() - 1) / pageSize) : 0;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
