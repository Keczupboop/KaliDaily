package net.kali.kaliDaily.Configs.Data;

import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class GuiInfo {
    public List<Integer> fillerSlots = new ArrayList<>();
    public List<Integer> rewardSlots = new ArrayList<>();
    public int prevPageSlot;
    public int nextPageSlot;
    public int playerProfileSlot;
    public int infoSignSlot;

    public InfoSign infoSign;

    public Component title;

    public GuiInfo(Component title, InfoSign infoSign) {
        this.title = title;
        this.infoSign = infoSign;
    }

    public void format(String[] rows) {
        for (int row = 0; row < rows.length; row++) {
            String cleanLine = rows[row].replaceAll("\\s+", "");

            for (int col = 0; col < cleanLine.length(); col++) {
                char ch = cleanLine.charAt(col);
                int slot = col + row * 9;

                switch (ch) {
                    case '#':
                        fillerSlots.add(slot);
                        break;
                    case '<':
                        prevPageSlot = slot;
                        break;
                    case '>':
                        nextPageSlot = slot;
                        break;
                    case 'x':
                        rewardSlots.add(slot);
                        break;
                    case 'P':
                        playerProfileSlot = slot;
                        break;
                    case 'S':
                        infoSignSlot = slot;
                        break;
                }
            }
        }

        //Adding prev page, next page so that if there is no second page then there will be filler item
        fillerSlots.add(prevPageSlot);
        fillerSlots.add(nextPageSlot);
    }
}
