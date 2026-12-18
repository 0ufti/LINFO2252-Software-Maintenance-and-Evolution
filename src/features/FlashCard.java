package features;

import java.util.List;
import java.util.Set;
import model.LearningModel;
import model.Question;
import model.UiLog;

public class FlashCard implements Feature {
    public String name() { return "FLASH CARD"; }
    public String page() { return "FLASHCARDS"; }
    public String label() { return "Flash cards"; }
    public boolean unlocked(Set<String> active, boolean statsBought) {
        return active.contains("PREMIUM");
    }

    public void addItems(LearningModel model, List<UiLog.Item> items) {
        if (!page().equals(model.getScreen())) return;
        // flash card page
        Question q = model.getFlashCard();
        if (q == null) return;

        items.add(new UiLog.Item("title", "page", "Flash card: " + model.getSubject(), "MAIN"));
        items.add(new UiLog.Item("text", "flash.question", q.getText(), "MAIN"));
        items.add(new UiLog.Item("text", "flash.answer", q.getCorrectAnswer(), "MAIN"));
    }
}
