package features;

import model.QuestionBank;

public class English implements Feature {
    public String name() { return "ENGLISH"; }
    public Type type() { return Type.SUBJECT; }
    public String label() { return "English"; }
    public boolean initialSubject() { return true; }

    public void addQuestions(QuestionBank bank) {
        bank.add(name(), "EASY", "Choose the correct translation of 'bonjour'.",
            "Hello", "Good night", "Thanks", "Sorry", 0, "'Bonjour' means hello in English.");
        bank.add(name(), "MEDIUM", "Which sentence uses the present perfect?",
            "She went home.", "She has gone home.", "She goes home.", "She will go home.", 1,
            "Present perfect: has/have + past participle.");
        bank.add(name(), "HARD", "Complete: 'Had I known, I ___ earlier.'",
            "leave", "will leave", "had left", "would have left", 3,
            "Had I known... I would have left.");
    }
}
