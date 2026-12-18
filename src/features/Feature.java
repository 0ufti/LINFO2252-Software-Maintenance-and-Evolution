package features;

import java.util.List;
import java.util.Set;
import model.LearningModel;
import model.QuestionBank;
import model.UiLog;

public interface Feature {
    enum Type { OPTIONAL, SUBJECT, UNIMPLEMENTED }

    // feature name
    String name();

    // choice from enum Type : subject? optionnal? not implemented?
    default Type type() { return Type.OPTIONAL; }

    // is it the default subject
    default boolean initialSubject() { return false; }

    // appends question bank
    default void addQuestions(QuestionBank bank) {}

    // a parent is enabled with its child
    default String parent() { return null; }

    // enables these features when enabled
    default Set<String> includes() { return Set.of(); }

    // conditions to enable
    default boolean unlocked(Set<String> active, boolean statsBought) { return true; }

    default void onActivate() {}
    default void onDeactivate() {}

    default void onAnswer(LearningModel model, boolean correct) {}

    // for logs and view, which page etc
    default void addItems(LearningModel model, List<UiLog.Item> items) {}
    default String page() { return null; }
    default String label() { return null; }
    default void onClick(LearningModel model, View view) {}

    interface View {
        String askText(String title, String prompt);
        void showMessage(String message);
    }
}
