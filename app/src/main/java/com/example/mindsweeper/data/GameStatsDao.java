package com.example.mindsweeper.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.mindsweeper.model.GameStats;
import java.util.List;

@Dao
public interface GameStatsDao {
    @Insert
    void insert(GameStats stats);

    @Query("SELECT * FROM game_stats WHERE difficulty = :difficulty AND isWin = 1 ORDER BY timeInSeconds ASC LIMIT 10")
    List<GameStats> getBestTimes(String difficulty);

    @Query("SELECT COUNT(*) FROM game_stats WHERE difficulty = :difficulty AND isWin = 1")
    int getWinCount(String difficulty);

    // 添加新方法
    @Query("SELECT * FROM game_stats ORDER BY date DESC LIMIT :limit")
    List<GameStats> getRecentGames(int limit);

    @Query("SELECT * FROM game_stats WHERE isWin = 1 ORDER BY timeInSeconds ASC")
    List<GameStats> getAllWins();

    @Query("DELETE FROM game_stats")
    void deleteAll();

    @Query("SELECT AVG(timeInSeconds) FROM game_stats WHERE difficulty = :difficulty AND isWin = 1")
    double getAverageTime(String difficulty);
}