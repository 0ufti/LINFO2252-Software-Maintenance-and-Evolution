import controller.Controller;
import features.*;
import model.FeatureManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeatureTest {
    private final Controller c = new Controller();
    private final String[] none = {};

    @Test
    void optionWithoutButton() {
        assertEquals(0, c.activate(none, new String[]{"STREAKS"}));
        assertInstanceOf(Streaks.class, c.getModel().activeFeature("STREAKS"));
        assertTrue(c.getModel().getItems().stream().anyMatch(i -> i.id.equals("streak")));
        assertEquals(0, c.activate(new String[]{"STREAKS"}, none));
        assertFalse(c.getModel().getItems().stream().anyMatch(i -> i.id.equals("streak")));
    }

    @Test
    void subjectProvidesQuestions() {
        FeatureManager manager = new FeatureManager();
        assertInstanceOf(English.class, manager.activeFeature("ENGLISH"));
        assertEquals(9, c.getModel().lessonCount());
        assertTrue(c.chooseSubject("physics"));
        assertTrue(c.startLesson("easy"));
        assertEquals("Newton", c.getQuestion().getCorrectAnswer());
    }

    @Test
    void premiumBundleAndPageClosure() {
        c.activate(none, new String[]{"PREMIUM", "FLASH CARD"});
        assertTrue(c.getModel().isOn("PROFILE SKIN"));
        assertTrue(c.open("STATS"));
        assertEquals(3, c.activate(new String[]{"STATS"}, none));
        assertTrue(c.getModel().isOn("STATS"));
        assertEquals(0, c.activate(new String[]{"PREMIUM"}, none));
        assertEquals("HOME", c.getScreen());
        assertFalse(c.getModel().isOn("FLASH CARD"));
        assertFalse(c.open("STATS"));
    }

    @Test
    void noPartialChangesOnConflict() {
        assertEquals(3, c.activate(new String[]{"SETTING"}, new String[]{"THEME", "BUG REPORT"}));
        assertFalse(c.getModel().isOn("BUG REPORT"));
        assertEquals(4, c.activate(new String[]{"SETTING"}, new String[]{"THEME", "FLASH CARD"}));
        assertFalse(c.getModel().isOn("GRAFICS"));
    }

    @Test
    void parentChainWorksInBothDirections() {
        c.activate(none, new String[]{"THEME"});
        c.buttonClicked("settings");
        assertEquals("SETTINGS", c.getScreen());
        assertTrue(c.getModel().getItems().stream().anyMatch(i -> i.text.equals("Theme: Dark")));
        c.activate(new String[]{"SETTING"}, none);
        assertEquals("HOME", c.getScreen());
        assertFalse(c.getModel().isOn("THEME"));
        assertFalse(c.getModel().isOn("GRAFICS"));
    }
}
