package com.cursedculling.energy;

public enum SorcererGrade {
    GRADE_4("Grade 4", 1),
    GRADE_3("Grade 3", 5),
    GRADE_2("Grade 2", 10),
    GRADE_1("Grade 1", 15),
    SPECIAL("Special Grade", 25);

    private final String displayName;
    private final int minLevel;

    SorcererGrade(String displayName, int minLevel) {
        this.displayName = displayName;
        this.minLevel = minLevel;
    }

    public String displayName() {
        return displayName;
    }

    public static SorcererGrade forLevel(int level) {
        SorcererGrade result = GRADE_4;
        for (SorcererGrade grade : values()) {
            if (level >= grade.minLevel) result = grade;
        }
        return result;
    }
}
