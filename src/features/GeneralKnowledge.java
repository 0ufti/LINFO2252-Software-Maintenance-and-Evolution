package features;

import model.QuestionBank;

public class GeneralKnowledge implements Feature {
    public String name() { return "GENERAL KNOWLEDGE"; }
    public Type type() { return Type.SUBJECT; }
    public String label() { return "General Knowledge"; }

    public void addQuestions(QuestionBank bank) {
        bank.add(name(), "EASY", "What is the capital of Belgium?",
            "Bruges", "Ghent", "Brussels", "Liège", 2, "Brussels is Belgium's capital.");
        bank.add(name(), "MEDIUM", "Which planet has the most prominent ring system?",
            "Venus", "Mars", "Mercury", "Saturn", 3, "Saturn is famous for its rings.");
        bank.add(name(), "HARD", "Who formulated the laws of planetary motion?",
            "Kepler", "Darwin", "Pasteur", "Faraday", 0, "Johannes Kepler formulated these laws.");
    }
}
