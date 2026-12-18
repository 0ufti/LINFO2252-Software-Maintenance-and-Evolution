package features;

import java.util.List;
import model.LearningModel;
import model.UiLog;

public class DailyGoal implements Feature {
    public String name() { return "DAILY GOAL"; }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        int done = model.getProgress().getTodayDone(model.today());
        items.add(new UiLog.Item("text", "goal", "Daily goal: " + done + "/1", "HEADER"));
    }
}
