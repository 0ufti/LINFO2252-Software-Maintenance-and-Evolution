package features;

import java.util.List;
import java.util.Set;
import model.LearningModel;
import model.UiLog;

public class Premium implements Feature {
    public String name() { return "PREMIUM"; }
    public Set<String> includes() { return Set.of("STATS", "PROFILE SKIN"); }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        items.add(new UiLog.Item("text", "premium", "Premium", "HEADER"));
    }
}
