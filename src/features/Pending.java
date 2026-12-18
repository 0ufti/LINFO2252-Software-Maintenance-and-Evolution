package features;

// not yet implemented
public enum Pending implements Feature {
    SMART_LEARNING_SYSTEM, PROFILE, PROFILE_INFO, USER_NAME, CONTENT, LEVELS,
    DIFFICULTIES, EASY, MEDIUM, HARD, SUBJECT_THEME, RULES, LEADERBROAD,
    BY_COUNTRY, FOR_THE_WORLD, LEARNING_SUBJECT, PASS, FREE_TO_PLAY, LIMITED_LIVE,
    ECONOMY, INGAME_CURRENCY, SHOP, INFINITE_LIVE, SOUND, VOLUME, SOUND_OUTPUT,
    RESOLUTION;

    @Override public Type type() { return Type.UNIMPLEMENTED; }
    @Override public String toString() {
        return this == SUBJECT_THEME ? "SUBJECT / THEME" : name().replace('_', ' ');
    }
}
