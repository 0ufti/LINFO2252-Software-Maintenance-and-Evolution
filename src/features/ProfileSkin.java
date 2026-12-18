package features;

import java.util.List;
import java.util.Set;
import model.LearningModel;
import model.UiLog;

public class ProfileSkin implements Feature {
    public String name() { return "PROFILE SKIN"; }
    public boolean unlocked(Set<String> active, boolean statsBought) {
        return active.contains("PREMIUM");
    }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        if (model.getScreen().equals("PROFILE")) {
            items.add(new UiLog.Item("text", "skin", "Premium skin enabled", "MAIN"));
        }
    }
}
