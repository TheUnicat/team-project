package entity;

/**
 * The session options for a planned course, including full-year and full-summer sessions.
 */
public enum CourseSession {
    FALL("Fall"),
    WINTER("Winter"),
    FALL_WINTER("Fall-Winter"),
    SUMMER_FIRST("Summer - First Half"),
    SUMMER_SECOND("Summer - Second Half"),
    SUMMER_FULL("Summer - Full");

    private final String displayName;

    CourseSession(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns whether this session spans two terms, which only full-year (Y) courses use.
     *
     * @return true for Fall-Winter and Summer - Full
     */
    public boolean isFullLength() {
        return this == FALL_WINTER || this == SUMMER_FULL;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
