package org.dekimu.scholar.learning;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Local, offline-first learning progress inspired by Duolingo-style streaks/XP
 * and Coursera-style resumable learning. No server account is implied.
 */
public class LearningProgressStore {
    private static final String PREFS = "dekimu_learning_progress";
    private static final String KEY_XP = "xp";
    private static final String KEY_DAILY_XP = "daily_xp";
    private static final String KEY_DAILY_XP_DATE = "daily_xp_date";
    private static final String KEY_STREAK = "streak";
    private static final String KEY_LAST_ACTIVITY_DATE = "last_activity_date";
    private static final String KEY_COMPLETED_LESSONS = "completed_lessons";
    private static final String KEY_MISTAKES_REVIEWED = "mistakes_reviewed";
    private static final String KEY_DAILY_GOAL = "daily_goal";

    private final SharedPreferences prefs;

    public LearningProgressStore(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getXp() { return prefs.getInt(KEY_XP, 0); }
    public int getStreak() { return prefs.getInt(KEY_STREAK, 0); }
    public int getCompletedLessons() { return prefs.getInt(KEY_COMPLETED_LESSONS, 0); }
    public int getMistakesReviewed() { return prefs.getInt(KEY_MISTAKES_REVIEWED, 0); }
    public int getDailyGoal() { return prefs.getInt(KEY_DAILY_GOAL, 10); }

    public int getDailyXp() {
        String today = today();
        if (!today.equals(prefs.getString(KEY_DAILY_XP_DATE, ""))) {
            return 0;
        }
        return prefs.getInt(KEY_DAILY_XP, 0);
    }

    public void setDailyGoal(int dailyGoal) {
        prefs.edit().putInt(KEY_DAILY_GOAL, Math.max(5, dailyGoal)).apply();
    }

    public synchronized void recordCompletedLesson(int xp, boolean mistakeReviewed) {
        String today = today();
        String lastActivity = prefs.getString(KEY_LAST_ACTIVITY_DATE, "");
        int newStreak;
        if (today.equals(lastActivity)) {
            newStreak = prefs.getInt(KEY_STREAK, 0);
        } else if (yesterday().equals(lastActivity)) {
            newStreak = prefs.getInt(KEY_STREAK, 0) + 1;
        } else {
            newStreak = 1;
        }

        int currentDailyXp = today.equals(prefs.getString(KEY_DAILY_XP_DATE, ""))
                ? prefs.getInt(KEY_DAILY_XP, 0) : 0;

        prefs.edit()
                .putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + Math.max(0, xp))
                .putInt(KEY_DAILY_XP, currentDailyXp + Math.max(0, xp))
                .putString(KEY_DAILY_XP_DATE, today)
                .putInt(KEY_STREAK, newStreak)
                .putString(KEY_LAST_ACTIVITY_DATE, today)
                .putInt(KEY_COMPLETED_LESSONS, prefs.getInt(KEY_COMPLETED_LESSONS, 0) + 1)
                .putInt(KEY_MISTAKES_REVIEWED, prefs.getInt(KEY_MISTAKES_REVIEWED, 0) + (mistakeReviewed ? 1 : 0))
                .apply();
    }

    public String lastActivityDate() { return prefs.getString(KEY_LAST_ACTIVITY_DATE, ""); }

    private static String today() { return format(new Date()); }

    private static String yesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -1);
        return format(calendar.getTime());
    }

    private static String format(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date);
    }
}
