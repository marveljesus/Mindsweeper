package com.example.mindsweeper.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "game_stats")
public class GameStats {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String difficulty;
    private long timeInSeconds;
    private Date date;
    private boolean isWin;

    public GameStats(String difficulty, long timeInSeconds, boolean isWin) {
        this.difficulty = difficulty;
        this.timeInSeconds = timeInSeconds;
        this.isWin = isWin;
        this.date = new Date();
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public long getTimeInSeconds() { return timeInSeconds; }
    public void setTimeInSeconds(long timeInSeconds) { this.timeInSeconds = timeInSeconds; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public boolean isWin() { return isWin; }
    public void setWin(boolean win) { isWin = win; }
}