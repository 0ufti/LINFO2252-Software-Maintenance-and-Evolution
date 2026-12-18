package features;

import model.QuestionBank;

public class Physics implements Feature {
    public String name() { return "PHYSICS"; }
    public Type type() { return Type.SUBJECT; }
    public String label() { return "Physics"; }

    public void addQuestions(QuestionBank bank) {
        bank.add(name(), "EASY", "Which SI unit measures force?",
            "Joule", "Newton", "Watt", "Pascal", 1, "Force is measured in newtons (N).");
        bank.add(name(), "MEDIUM", "A 2 kg object accelerates at 3 m/s². What is the net force?",
            "1.5 N", "5 N", "6 N", "9 N", 2, "F = ma = 2 x 3 = 6 N.");
        bank.add(name(), "HARD", "If velocity doubles, kinetic energy becomes...",
            "2 times", "4 times", "8 times", "Unchanged", 1,
            "Kinetic energy is 1/2 mv², so it becomes four times bigger.");
    }
}
