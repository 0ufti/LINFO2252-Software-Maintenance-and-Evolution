package features;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import model.LearningModel;
import model.UiLog;

public class BugReport implements Feature {
    private final Path file;

    public BugReport() { this(Path.of("bug-reports.txt")); }
    public BugReport(Path file) { this.file = file; }

    @Override public String name() { return "BUG REPORT"; }
    @Override public String label() { return "Report a bug"; }

    @Override
    public void onClick(LearningModel model, View view) {
        String context = snapshot(model);
        String description = view.askText(label(), "Describe the problem:");
        if (description == null) return;
        if (description.isBlank()) {
            view.showMessage("Empty report. Nothing saved.");
            return;
        }
        try {
            String report = context + "Description: " + description.strip() + "\n\n";
            Files.writeString(file, report, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            view.showMessage("Report saved in " + file);
        } catch (IOException e) {
            view.showMessage("Could not save report: " + e.getMessage());
        }
    }

    private String snapshot(LearningModel model) {
        // the terminal can change the page while the form is open
        synchronized (model) {
            String question = "-";
            for (UiLog.Item item : model.getItems()) {
                if (item.id.equals("question") || item.id.equals("flash.question")) {
                    question = item.text;
                }
            }
            return "--- Bug Report " + OffsetDateTime.now() + " ---\n"
                + "Page: " + model.getScreen() + "\nSubject: " + model.getSubject()
                + "\nQuestion: " + question + "\nPremium: " + model.isOn("PREMIUM")
                + "\nLogs:\n" + String.join("\n", model.getLogs()) + "\n";
        }
    }
}
