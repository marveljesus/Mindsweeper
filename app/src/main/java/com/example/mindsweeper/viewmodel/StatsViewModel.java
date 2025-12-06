package com.example.mindsweeper.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.mindsweeper.data.GameStatsDao;
import com.example.mindsweeper.data.GameDatabase;
import com.example.mindsweeper.data.AppPreferences;
import com.example.mindsweeper.model.GameStats;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatsViewModel extends AndroidViewModel {
    private AppPreferences preferences;
    private GameStatsDao gameStatsDao;
    private ExecutorService executorService;

    private MutableLiveData<List<GameStats>> gameStatsLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> totalGames = new MutableLiveData<>(0);
    private MutableLiveData<Integer> totalWins = new MutableLiveData<>(0);
    private MutableLiveData<Float> winRate = new MutableLiveData<>(0f);

    // 最佳时间数据
    private MutableLiveData<String> beginnerBestTime = new MutableLiveData<>("--:--");
    private MutableLiveData<String> intermediateBestTime = new MutableLiveData<>("--:--");
    private MutableLiveData<String> expertBestTime = new MutableLiveData<>("--:--");
    private MutableLiveData<String> timeTrialBestTime = new MutableLiveData<>("--:--");

    public StatsViewModel(@NonNull Application application) {
        super(application);
        preferences = AppPreferences.getInstance(application);

        // 初始化数据库
        GameDatabase database = GameDatabase.getInstance(application);
        gameStatsDao = database.gameStatsDao();

        // 创建线程池用于数据库操作
        executorService = Executors.newSingleThreadExecutor();

        // 加载统计数据
        loadStatistics();
    }

    public void loadStatistics() {
        // 从 SharedPreferences 加载数据
        loadFromPreferences();

        // 从数据库加载详细记录（可选）
        loadFromDatabase();
    }

    private void loadFromPreferences() {
        // 加载最佳时间
        beginnerBestTime.setValue(preferences.getHighScoreFormatted("BEGINNER"));
        intermediateBestTime.setValue(preferences.getHighScoreFormatted("INTERMEDIATE"));
        expertBestTime.setValue(preferences.getHighScoreFormatted("EXPERT"));
        timeTrialBestTime.setValue(preferences.getHighScoreFormatted("TIMER_TRIAL"));

        // 加载总体统计
        totalGames.setValue(preferences.getTotalGamesPlayed());
        totalWins.setValue(preferences.getTotalWins());
        winRate.setValue(preferences.getWinRate());
    }

    private void loadFromDatabase() {
        executorService.execute(() -> {
            // 加载最近10场游戏记录
            List<GameStats> recentGames = gameStatsDao.getRecentGames(10);
            gameStatsLiveData.postValue(recentGames);
        });
    }

    public void resetAllStatistics() {
        // 重置 SharedPreferences 中的数据
        preferences.resetHighScores();
        preferences.clearAllData();

        // 清空数据库
        executorService.execute(() -> {
            // 如果需要清空数据库表，可以在这里实现
            // gameStatsDao.deleteAll();
        });

        // 重新加载数据
        loadFromPreferences();
    }

    public void resetHighScoresOnly() {
        preferences.resetHighScores();
        loadFromPreferences();
    }

    // ============== Getter 方法 ==============

    public LiveData<String> getBeginnerBestTime() {
        return beginnerBestTime;
    }

    public LiveData<String> getIntermediateBestTime() {
        return intermediateBestTime;
    }

    public LiveData<String> getExpertBestTime() {
        return expertBestTime;
    }

    public LiveData<String> getTimeTrialBestTime() {
        return timeTrialBestTime;
    }

    public LiveData<Integer> getTotalGames() {
        return totalGames;
    }

    public LiveData<Integer> getTotalWins() {
        return totalWins;
    }

    public LiveData<Float> getWinRate() {
        return winRate;
    }

    public LiveData<List<GameStats>> getGameStatsLiveData() {
        return gameStatsLiveData;
    }

    // 获取成就列表
    public String getAchievementsText() {
        StringBuilder achievements = new StringBuilder();

        if (preferences.isAchievementUnlocked("beginner_under_10")) {
            achievements.append("🏆 Beginner Master - Complete under 10s\n");
        }

        if (preferences.isAchievementUnlocked("expert_under_100")) {
            achievements.append("🏆 Expert Speedster - Complete under 100s\n");
        }

        if (preferences.isAchievementUnlocked("first_10_wins")) {
            achievements.append("🏆 First 10 Wins\n");
        }

        if (preferences.isAchievementUnlocked("master_50_wins")) {
            achievements.append("🏆 Master - 50 Wins\n");
        }

        // 检查无猜成就
        // 这里可以根据需要添加更多成就

        if (achievements.length() == 0) {
            return "No achievements yet. Keep playing!";
        }

        return achievements.toString();
    }

    // 获取格式化数据用于显示
    public String getFormattedWinRate() {
        float rate = winRate.getValue() != null ? winRate.getValue() : 0f;
        return String.format("%.1f%%", rate);
    }

    public String getFormattedTotalGames() {
        Integer games = totalGames.getValue();
        return games != null ? String.valueOf(games) : "0";
    }

    public String getFormattedTotalWins() {
        Integer wins = totalWins.getValue();
        return wins != null ? String.valueOf(wins) : "0";
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}