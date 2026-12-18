package features;

import java.util.List;
import model.LearningModel;
import model.UiLog;

public class Streaks implements Feature {
    public String name() { return "STREAKS"; }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        items.add(new UiLog.Item("text", "streak", "Streak: " + model.getProgress().getStreak(), "HEADER"));
    }
}
