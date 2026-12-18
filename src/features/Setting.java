package features;

import java.util.List;
import model.LearningModel;
import model.UiLog;

public class Setting implements Feature {
    public String name() { return "SETTING"; }
    public String page() { return "SETTINGS"; }
    public String label() { return "Settings"; }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        if (!page().equals(model.getScreen())) return;
        // settings
        items.add(new UiLog.Item("title", "page", "Settings", "MAIN"));

        String theme = "Light";

        if (model.isOn("THEME")) {
            theme = "Dark";
        }

        items.add(new UiLog.Item("text", "theme", "Theme: " + theme, "MAIN"));
    }
}
