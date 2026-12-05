package com.cursedculling.entity;

import net.minecraft.util.RandomSource;

public enum CurseGrade {
    //          grade  hp    dmg   scale  mastery XP  spawn weight
    GRADE_4(4, 16f, 3f, 0.85f, 10f, 70),
    GRADE_3(3, 30f, 5f, 1.00f, 25f, 22),
    GRADE_2(2, 60f, 8f, 1.25f, 60f, 7),
    GRADE_1(1, 120f, 12f, 1.60f, 150f, 1);

    public final int grade;
    public final float health;
    public final float damage;
    public final float scale;
    public final float masteryXp;
    public final int weight;

    CurseGrade(int grade, float health, float damage, float scale, float masteryXp, int weight) {
        this.grade = grade;
        this.health = health;
        this.damage = damage;
        this.scale = scale;
        this.masteryXp = masteryXp;
        this.weight = weight;
    }

    public static CurseGrade of(int grade) {
        for (CurseGrade g : values()) {
            if (g.grade == grade) return g;
        }
        return GRADE_4;
    }

    public static CurseGrade random(RandomSource random) {
        int total = 0;
        for (CurseGrade g : values()) total += g.weight;
        int roll = random.nextInt(total);
        for (CurseGrade g : values()) {
            roll -= g.weight;
            if (roll < 0) return g;
        }
        return GRADE_4;
    }
}
