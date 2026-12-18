package model;

import features.Feature;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


// application model
public class LearningModel {
    private FeatureManager features = new FeatureManager();
    private QuestionBank bank = new QuestionBank(features);
    private Progress progress = new Progress();
    private UiLog log = new UiLog();
    private List<Runnable> listeners = new ArrayList<>();
    private LivesPolicy freeLives = new FreeLives();
    private LivesPolicy premiumLives = new PremiumLives();
    private Clock clock;

    private String screen = "HOME";
    private String difficulty = "EASY";
    private Question question = null;
    private String message = "Choose a subject and difficulty.";

    public LearningModel() { this(Clock.systemDefaultZone()); }
    public LearningModel(Clock clock) {
        this.clock = clock;
        refresh();
    }

    public synchronized void addListener(Runnable listener) {
        listeners.add(listener);
        listener.run();
    }
    public synchronized void removeListener(Runnable listener) { listeners.remove(listener); }

    public synchronized String[] getLogs() { return log.getLines(); }
    public synchronized List<UiLog.Item> getItems() { return log.getItems(); }
    public synchronized List<UiLog.Item> getFeatureItems() { return log.getItems("features"); }
    public synchronized String getSubject() { return features.getSubject(); }
    public synchronized String getScreen() { return screen; }
    public synchronized String getDifficulty() { return difficulty; }
    public synchronized Question getQuestion() { return question; }
    public synchronized String getMessage() { return message; }
    public synchronized Progress getProgress() { return progress; }
    public synchronized boolean isOn(String name) { return features.isOn(name); }
    public synchronized String getLivesText() { return policy().displayLives(progress); }

    private LivesPolicy policy() {
        if (features.isOn("PREMIUM")) return premiumLives;
        return freeLives;
    }
    public int lessonCount() { return bank.size(); }
    public synchronized Question getFlashCard() { return bank.get(getSubject(), "EASY"); }
    public synchronized Feature activeFeature(String name) { return features.activeFeature(name); }

    public LocalDate today() { return LocalDate.now(clock); }

    public synchronized int changeFeatures(FeatureCommand command) {
        String previous = features.getSubject();
        int code = command.execute(features, progress.hasStats());
        if (code != 0) return code;
        if (!previous.equals(features.getSubject())) {
            screen = "HOME";
            question = null;
        }
        for (Feature feature : features.all()) {
            if (screen.equals(feature.page()) && !features.isOn(feature.name())) screen = "HOME";
        }
        message = "Features changed.";
        refresh();
        return 0;
    }

    public synchronized boolean open(String page) {
        page = page.toUpperCase();
        boolean available = page.equals("HOME") || page.equals("SHOP") || page.equals("PROFILE");
        for (Feature feature : features.enabled()) {
            if (page.equals(feature.page())) available = true;
        }
        if (!available) return false;
        screen = page;
        question = null;
        message = "";
        refresh();
        return true;
    }

    public synchronized boolean startLesson(String level) {
        level = level.toUpperCase();
        if (!level.equals("EASY") && !level.equals("MEDIUM") && !level.equals("HARD")) return false;
        if (!policy().canPlay(progress)) {
            message = "No lives left. Buy a refill or use Premium.";
            screen = "HOME";
            refresh();
            return false;
        }
        difficulty = level;
        question = bank.get(features.getSubject(), difficulty);
        if (question == null) return false;
        screen = "QUESTION";
        message = "";
        refresh();
        return true;
    }

    public synchronized boolean answer(int answer) {
        if (!screen.equals("QUESTION") || question == null || answer < 0 || answer > 3) {
            message = "No question or invalid answer.";
            refresh();
            return false;
        }

        boolean good = question.checkAnswer(answer);

        if (good) {
            boolean first = progress.correct(features.getSubject(), difficulty, today(), features.isOn("DAILY GOAL"));
            if (first) message = "Correct! +"+Config.LEVEL_REWARD+" coins. " + question.getExplanation();
            else message = "Correct! " + question.getExplanation();
        } else {
            progress.wrong();
            policy().wrongAnswer(progress);
            message = "Wrong. " + question.getExplanation();
        }
        question = null;
        screen = "RESULT";
        for (Feature feature : features.enabled()) feature.onAnswer(this, good);
        refresh();
        return good;
    }

    public synchronized boolean buy(String item) {
        item = item.toLowerCase();

        if (item.equals("stats")) {
            if (features.isOn("STATS")) { message = "Already unlocked."; refresh(); return false; }
            if (!progress.spend(Config.STATS_PRICE)) { message = "Not enough coins ("+Config.STATS_PRICE+" needed)."; refresh(); return false; }
            progress.buyStats();
            features.change(new String[0], new String[]{"STATS"}, true);
            message = "Statistics unlocked!";
        } else if (item.equals("premium")) {
            if (features.isOn("PREMIUM")) { message = "Already premium."; refresh(); return false; }
            if (!progress.spend(Config.PREMIUM_PRICE)) { message = "Not enough coins ("+Config.PREMIUM_PRICE+" needed)."; refresh(); return false; }
            features.change(new String[0], new String[]{"PREMIUM"}, progress.hasStats());
            message = "Premium unlocked!";
        } else if (item.equals("refill")) {
            if (progress.getLives() == Config.MAX_LIVES || !progress.spend(Config.REFILL_PRICE)) {
                message = "Cannot refill now ("+Config.REFILL_PRICE+" coins, and you must be missing lives).";
                refresh();
                return false;
            }
            progress.refill();
            message = "Lives refilled!";
        } else return false;
        refresh();
        return true;
    }

    private UiLog.Item item(String type, String id, String text, String place) {
        return new UiLog.Item(type, id, text, place);
    }

    private void updateHeader() {
        List<UiLog.Item> header = new ArrayList<>();

        header.add(item("text", "title", "Smart Learning - SME33", "HEADER"));
        header.add(item("text", "coins", "Coins: " + progress.getCoins(), "HEADER"));
        header.add(item("text", "lives", policy().displayLives(progress), "HEADER"));

        log.update("header", header);
    }

    private void updateNavigation() {
        List<UiLog.Item> nav = new ArrayList<>();

        nav.add(item("button", "home", "Home", "NAV"));
        nav.add(item("button", "shop", "Shop", "NAV"));
        nav.add(item("button", "profile", "Profile", "NAV"));

        for (Feature feature : features.enabled()) {
            if (feature.type() == Feature.Type.SUBJECT || feature.label() == null) continue;
            String id = feature.page() == null ? "feature." + feature.name() : feature.page().toLowerCase();
            nav.add(item("button", id, feature.label(), "NAV"));
        }

        log.update("nav", nav);
    }

    private void updateMain() {
        List<UiLog.Item> main = new ArrayList<>();

        if (screen.equals("HOME")) {

            // home page
            main.add(item("title", "page", "Learning: " + features.getSubject(), "MAIN"));

            for (Feature feature : features.all()) {
                if (feature.type() == Feature.Type.SUBJECT) {
                    String id = feature.name().toLowerCase();
                    if (id.equals("general knowledge")) id = "general";
                    String label = feature.label() == null ? feature.name() : feature.label();
                    main.add(item("button", "subject." + id, label, "MAIN"));
                }
            }

            String[] levels = {"EASY", "MEDIUM", "HARD"};

            for (String d : levels) {
                String label = d;

                // show if the level is already completed
                if (progress.hasFinished(features.getSubject(), d)) {
                    label = label + " (done)";
                }

                main.add(item("button", "lesson." + d.toLowerCase(), label, "MAIN"));
            }

        } else if (screen.equals("QUESTION") && question != null) {

            // question page
            main.add(item("title", "page", features.getSubject() + " / " + difficulty, "MAIN"));
            main.add(item("text", "question", question.getText(), "MAIN"));

            String[] answers = question.getAnswers();

            // one button per answer
            for (int i = 0; i < answers.length; i++) {
                String answerText = (i + 1) + ". " + answers[i];
                main.add(item("button", "answer." + i, answerText, "MAIN"));
            }

        } else if (screen.equals("RESULT")) {

            // after answering
            main.add(item("title", "page", "Lesson finished", "MAIN"));
            main.add(item("button", "retry", "Try again", "MAIN"));

        } else if (screen.equals("SHOP")) {

            // shop
            main.add(item("title", "page", "Shop", "MAIN"));

            if (!features.isOn("STATS")) {
                main.add(item("button", "buy.stats", "Statistics - "+Config.STATS_PRICE+" coins", "MAIN"));
            }

            if (!features.isOn("PREMIUM")) {
                main.add(item("button", "buy.premium", "Premium - "+Config.PREMIUM_PRICE+" coins", "MAIN"));
            }

            if (progress.getLives() < Config.MAX_LIVES) {
                main.add(item("button", "buy.refill", "Refill lives - "+Config.REFILL_PRICE+" coins", "MAIN"));
            }

        } else if (screen.equals("PROFILE")) {

            // profile page
            main.add(item("title", "page", "Profile", "MAIN"));
            main.add(item("text", "user", "Demo learner", "MAIN"));
            main.add(item("text", "completed", "Completed: " + progress.getFinishedCount() + "/" + lessonCount(), "MAIN"));

        }

        // display a message if there is one for example after finishing a lesson or buying something
        if (!message.isEmpty()) {
            main.add(item("text", "notice", message, "MAIN"));
        }

        log.update("main", main);
    }

    // converts the current model in a list of items for the UI
    // we store them in lists so that we can also use them in logs
    private void refresh() {

        updateHeader();
        updateNavigation();
        updateMain();
        List<UiLog.Item> extra = new ArrayList<>();
        for (Feature feature : features.enabled()) feature.addItems(this, extra);
        log.update("features", extra);

        // notify the listeners so they can update
        for (Runnable r : listeners) {
            r.run();
        }
    }
}
