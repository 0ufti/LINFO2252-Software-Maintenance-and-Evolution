package model;

import java.util.HashMap;
import java.util.Map;

public class QuestionBank {
    private Map<String, Question> questions = new HashMap<>();

    public QuestionBank() { this(new FeatureManager()); }

    public QuestionBank(FeatureManager features) {
        for (var feature : features.all()) feature.addQuestions(this);
    }

    public int size() { return questions.size(); }

    public void add(String subject, String difficulty, String text,
                     String a, String b, String c, String d, int answer, String explanation) {
        questions.put(subject + ":" + difficulty,
            new Question(text, new String[]{a, b, c, d}, answer, explanation));
    }

    public Question get(String subject, String difficulty) {
        return questions.get(subject + ":" + difficulty);
    }
}
