package com.example.mindsweeper.data;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPreferences {
    private static final String PREF_NAME = "MindSweeperPrefs";
    private static final String KEY_HIGH_SCORE_BEGINNER = "high_score_beginner";
    private static final String KEY_HIGH_SCORE_INTERMEDIATE = "high_score_intermediate";
    private static final String KEY_HIGH_SCORE_EXPERT = "high_score_expert";
    private static final String KEY_TIME_TRIAL_BEST = "time_trial_best"; // 修正了拼写错误
    private static final String KEY_TOTAL_GAMES_PLAYED = "total_games_played";
    private static final String KEY_TOTAL_WINS = "total_wins";
    private static final String KEY_SOUND_ENABLED = "sound_enabled";
    private static final String KEY_VIBRATION_ENABLED = "vibration_enabled";
    private static final String KEY_FIRST_TIME_USER = "first_time_user";
    private static final String KEY_LAST_DIFFICULTY = "last_difficulty";

    private static AppPreferences instance;
    private SharedPreferences preferences;

    private AppPreferences(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized AppPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new AppPreferences(context.getApplicationContext());
        }
        return instance;
    }

    // ==================== 高分记录相关 ====================

    public long getHighScore(String difficulty) {
        switch (difficulty.toUpperCase()) {
            case "BEGINNER":
                return preferences.getLong(KEY_HIGH_SCORE_BEGINNER, Long.MAX_VALUE);
            case "INTERMEDIATE":
                return preferences.getLong(KEY_HIGH_SCORE_INTERMEDIATE, Long.MAX_VALUE);
            case "EXPERT":
                return preferences.getLong(KEY_HIGH_SCORE_EXPERT, Long.MAX_VALUE);
            case "TIME_TRIAL":
                return preferences.getLong(KEY_TIME_TRIAL_BEST, 0);
            default:
                return Long.MAX_VALUE;
        }
    }

    public void setHighScore(String difficulty, long timeInSeconds) {
        SharedPreferences.Editor editor = preferences.edit();
        switch (difficulty.toUpperCase()) {
            case "BEGINNER":
                long currentBeginner = getHighScore("BEGINNER");
                if (timeInSeconds < currentBeginner) {
                    editor.putLong(KEY_HIGH_SCORE_BEGINNER, timeInSeconds);
                }
                break;
            case "INTERMEDIATE":
                long currentIntermediate = getHighScore("INTERMEDIATE");
                if (timeInSeconds < currentIntermediate) {
                    editor.putLong(KEY_HIGH_SCORE_INTERMEDIATE, timeInSeconds);
                }
                break;
            case "EXPERT":
                long currentExpert = getHighScore("EXPERT");
                if (timeInSeconds < currentExpert) {
                    editor.putLong(KEY_HIGH_SCORE_EXPERT, timeInSeconds);
                }
                break;
            case "TIME_TRIAL": // 保持一致性
                long currentTrial = getHighScore("TIME_TRIAL");
                if (timeInSeconds > currentTrial) {
                    editor.putLong(KEY_TIME_TRIAL_BEST, timeInSeconds);
                }
                break;
        }
        editor.apply();
    }

    public String getHighScoreFormatted(String difficulty) {
        long seconds = getHighScore(difficulty);
        if (seconds == Long.MAX_VALUE || seconds == 0) {
            return "--:--";
        }
        return formatTime(seconds);
    }

    // ==================== 游戏统计相关 ====================

    public void incrementGamesPlayed() {
        int current = preferences.getInt(KEY_TOTAL_GAMES_PLAYED, 0);
        preferences.edit().putInt(KEY_TOTAL_GAMES_PLAYED, current + 1).apply();
    }

    public void incrementWins() {
        int current = preferences.getInt(KEY_TOTAL_WINS, 0);
        preferences.edit().putInt(KEY_TOTAL_WINS, current + 1).apply();
    }

    public int getTotalGamesPlayed() {
        return preferences.getInt(KEY_TOTAL_GAMES_PLAYED, 0);
    }

    public int getTotalWins() {
        return preferences.getInt(KEY_TOTAL_WINS, 0);
    }

    public float getWinRate() {
        int games = getTotalGamesPlayed();
        int wins = getTotalWins();
        if (games == 0) return 0;
        return (wins * 100.0f) / games;
    }

    // ==================== 重置统计的方法 ====================

    public void resetAllStatistics() {
        SharedPreferences.Editor editor = preferences.edit();

        // 重置游戏统计
        editor.putInt(KEY_TOTAL_GAMES_PLAYED, 0);
        editor.putInt(KEY_TOTAL_WINS, 0);

        // 重置高分记录
        editor.remove(KEY_HIGH_SCORE_BEGINNER);
        editor.remove(KEY_HIGH_SCORE_INTERMEDIATE);
        editor.remove(KEY_HIGH_SCORE_EXPERT);
        editor.remove(KEY_TIME_TRIAL_BEST);

        // 重置所有成就（找出所有以"achievement_"开头的key）
        SharedPreferences allPrefs = preferences;
        for (String key : allPrefs.getAll().keySet()) {
            if (key.startsWith("achievement_")) {
                editor.remove(key);
            }
        }

        editor.apply();
    }

    public void resetHighScores() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove(KEY_HIGH_SCORE_BEGINNER);
        editor.remove(KEY_HIGH_SCORE_INTERMEDIATE);
        editor.remove(KEY_HIGH_SCORE_EXPERT);
        editor.remove(KEY_TIME_TRIAL_BEST);
        editor.apply();
    }

    public void resetGameStats() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt(KEY_TOTAL_GAMES_PLAYED, 0);
        editor.putInt(KEY_TOTAL_WINS, 0);
        editor.apply();
    }

    // ==================== 设置相关 ====================

    public boolean isSoundEnabled() {
        return preferences.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public boolean isVibrationEnabled() {
        return preferences.getBoolean(KEY_VIBRATION_ENABLED, true);
    }

    public void setVibrationEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply();
    }

    public boolean isFirstTimeUser() {
        return preferences.getBoolean(KEY_FIRST_TIME_USER, true);
    }

    public void setFirstTimeUserComplete() {
        preferences.edit().putBoolean(KEY_FIRST_TIME_USER, false).apply();
    }

    public String getLastDifficulty() {
        return preferences.getString(KEY_LAST_DIFFICULTY, "BEGINNER");
    }

    public void setLastDifficulty(String difficulty) {
        preferences.edit().putString(KEY_LAST_DIFFICULTY, difficulty).apply();
    }

    // ==================== 成就相关 ====================

    public void unlockAchievement(String achievementKey) {
        preferences.edit().putBoolean("achievement_" + achievementKey, true).apply();
    }

    public boolean isAchievementUnlocked(String achievementKey) {
        return preferences.getBoolean("achievement_" + achievementKey, false);
    }

    // 获取已解锁成就的数量
    public int getAchievementCount() {
        int count = 0;
        SharedPreferences allPrefs = preferences;
        for (String key : allPrefs.getAll().keySet()) {
            if (key.startsWith("achievement_")) {
                if (preferences.getBoolean(key, false)) {
                    count++;
                }
            }
        }
        return count;
    }

    // ==================== 工具方法 ====================

    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    public void clearAllData() {
        preferences.edit().clear().apply();
    }

    // ==================== 新增：检查是否有统计数据的辅助方法 ====================

    public boolean hasStatistics() {
        return getTotalGamesPlayed() > 0 ||
                getHighScore("BEGINNER") < Long.MAX_VALUE ||
                getHighScore("INTERMEDIATE") < Long.MAX_VALUE ||
                getHighScore("EXPERT") < Long.MAX_VALUE ||
                getHighScore("TIME_TRIAL") > 0;
    }
}