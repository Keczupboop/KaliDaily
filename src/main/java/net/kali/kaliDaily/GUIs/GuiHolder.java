package net.kali.kaliDaily.GUIs;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Consumer;

public class GuiHolder implements InventoryHolder {
    private Inventory inventory;
    public Map<Integer, Consumer<Player>> LPMactions;
    public Map<Integer, Consumer<Player>> PPMactions;

    public void setActions(Map<Integer, Consumer<Player>> LPMactions, Map<Integer, Consumer<Player>> PPMactions) {
        this.LPMactions = LPMactions;
        this.PPMactions = PPMactions;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
