package features;

import java.util.List;
import java.util.Set;
import model.LearningModel;
import model.UiLog;

public class Stats implements Feature {
    public String name() { return "STATS"; }
    public String page() { return "STATS"; }
    public String label() { return "Statistics"; }
    public boolean unlocked(Set<String> active, boolean statsBought) {
        return statsBought || active.contains("PREMIUM");
    }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        if (!page().equals(model.getScreen())) return;
        // stats page
        items.add(new UiLog.Item("title", "page", "Statistics", "MAIN"));
        items.add(new UiLog.Item("text", "correct", "Correct: " + model.getProgress().getGoodAnswers(), "MAIN"));
        items.add(new UiLog.Item("text", "wrong", "Wrong: " + model.getProgress().getBadAnswers(), "MAIN"));
        items.add(new UiLog.Item("text", "completed", "Completed: " + model.getProgress().getFinishedCount() + "/" + model.lessonCount(), "MAIN"));
    }
}
