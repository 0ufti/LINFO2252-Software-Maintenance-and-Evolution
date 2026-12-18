import controller.Controller;
import features.BugReport;
import features.Feature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BugReportTest {
    @TempDir Path directory;
    private final Controller controller = new Controller();
    private final String[] none = {};
    private final String[] bug = {"BUG REPORT"};

    private boolean hasButton() {
        return Arrays.asList(controller.getStateAsLog())
            .contains("button|feature.BUG REPORT|Report a bug|NAV");
    }

    @Test
    void toggleButton() {
        assertFalse(hasButton());
        assertEquals(0, controller.activate(none, bug));
        assertTrue(hasButton());
        assertInstanceOf(BugReport.class, controller.getModel().activeFeature("BUG REPORT"));
        assertEquals(0, controller.activate(bug, none));
        assertFalse(hasButton());
        assertNull(controller.getModel().activeFeature("BUG REPORT"));
    }

    private class TestView implements Feature.View {
        String text, message;
        TestView(String text) { this.text = text; }
        public String askText(String title, String prompt) {
            controller.open("SHOP"); // simulate a terminal command during input
            return text;
        }
        public void showMessage(String message) { this.message = message; }
    }

    @Test
    void captureBeforeInputAndAppend() throws IOException {
        Path file = directory.resolve("reports.txt");
        BugReport action = new BugReport(file);
        controller.activate(none, new String[]{"BUG REPORT", "PREMIUM", "PHYSICS"});
        assertTrue(controller.startLesson("EASY"));
        String logs = String.join("\n", controller.getStateAsLog());
        String question = controller.getQuestion().getText();
        action.onClick(controller.getModel(), new TestView("Écran figé"));
        String first = Files.readString(file);
        assertTrue(first.contains("Page: QUESTION\nSubject: PHYSICS\nQuestion: " + question));
        assertTrue(first.contains("Premium: true\nLogs:\n" + logs));
        assertTrue(first.contains("Description: Écran figé"));
        action.onClick(controller.getModel(), new TestView("Second"));
        String both = Files.readString(file);
        assertTrue(both.startsWith(first));
        assertTrue(both.substring(first.length()).contains("Page: SHOP"));
        assertTrue(both.endsWith("Description: Second\n\n"));
    }

    @Test
    void cancelOrBlankDoesNotWrite() {
        Path file = directory.resolve("reports.txt");
        BugReport action = new BugReport(file);
        action.onClick(controller.getModel(), new TestView(null));
        action.onClick(controller.getModel(), new TestView("  "));
        assertFalse(Files.exists(file));
    }

    @Test
    void writeFailureIsDisplayed() {
        TestView view = new TestView("Test");
        new BugReport(directory).onClick(controller.getModel(), view);
        assertTrue(view.message.startsWith("Could not save report"));
    }
}
