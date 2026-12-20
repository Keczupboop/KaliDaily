package net.kali.kaliDaily.Configs.Data.Reward;

import java.util.List;
import java.util.Map;

public class Reward {
    //Day is ID too
    public int day;
    //Permission -> List of commands
    public Map<String, List<String>> cmds;
    public RewardItem rewardItem;

    public Reward(int day, Map<String, List<String>> cmds, RewardItem rewardItem) {
        this.day = day;
        this.cmds = cmds;
        this.rewardItem = rewardItem;
    }
}
