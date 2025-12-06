package com.example.mindsweeper.viewmodel;


import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.mindsweeper.data.AppPreferences;
import com.example.mindsweeper.model.Board;
import com.example.mindsweeper.model.Difficulty;

public class GameViewModel extends AndroidViewModel {
    private Board board;
    private Difficulty difficulty;
    private AppPreferences preferences;

    private MutableLiveData<Board> boardLiveData = new MutableLiveData<>();
    private MutableLiveData<Integer> timerLiveData = new MutableLiveData<>(0);
    private MutableLiveData<Boolean> gameOverLiveData = new MutableLiveData<>(false);
    private MutableLiveData<Boolean> gameWonLiveData = new MutableLiveData<>(false);
    private MutableLiveData<Long> bestTimeLiveData = new MutableLiveData<>(Long.MAX_VALUE);
    private MutableLiveData<String> gameStatusLiveData = new MutableLiveData<>("Ready");

    private long startTime;
    private boolean timerRunning;
    private long finalTime;
    private Thread timerThread;

    public GameViewModel(@NonNull Application application) {
        super(application);
        preferences = AppPreferences.getInstance(application);
    }

    public void initGame(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.board = new Board(difficulty.getRows(), difficulty.getCols(), difficulty.getMines());
        this.boardLiveData.setValue(board);
        this.gameOverLiveData.setValue(false);
        this.gameWonLiveData.setValue(false);
        this.timerLiveData.setValue(0);
        this.gameStatusLiveData.setValue("Game Started");
        this.startTime = System.currentTimeMillis();
        this.finalTime = 0;

        // 加载该难度的最佳时间
        long bestTime = preferences.getHighScore(difficulty.name());
        bestTimeLiveData.setValue(bestTime);

        // 记录游戏开始
        preferences.incrementGamesPlayed();
        preferences.setLastDifficulty(difficulty.name());

        startTimer();
    }

    public void revealCell(int x, int y) {
        Log.d("GameViewModel", "═══════════════════════════════════════");
        Log.d("GameViewModel", "revealCell(" + x + ", " + y + ")");

        if (board == null) {
            Log.e("GameViewModel", "Board is null!");
            return;
        }

        Log.d("GameViewModel", "Board rows: " + board.getRows() + ", cols: " + board.getCols());

        try {
            board.revealCell(x, y);

            // 检查游戏状态
            if (board.isGameOver()) {
                Log.d("GameViewModel", "Game Over detected");
                gameOverLiveData.postValue(true);
                gameStatusLiveData.postValue("Game Over!");
                stopTimer();
                saveGameResult(false);
            } else if (board.isGameWon()) {
                Log.d("GameViewModel", "Game Won detected");
                gameWonLiveData.postValue(true);
                finalTime = (System.currentTimeMillis() - startTime) / 1000;
                gameStatusLiveData.postValue("You Win! Time: " + finalTime + "s");
                stopTimer();
                saveGameResult(true);
                checkAndUpdateHighScore();
                checkAchievements();
            }

            // 更新UI
            boardLiveData.postValue(board);

        } catch (Exception e) {
            Log.e("GameViewModel", "Error in revealCell: " + e.getMessage());
            e.printStackTrace();

            // 显示错误消息
            gameStatusLiveData.postValue("Error: " + e.getMessage());
        }
    }

    public void toggleFlag(int x, int y) {
        if (board == null || board.isGameOver() || board.isGameWon()) return;

        board.toggleFlag(x, y);
        boardLiveData.setValue(board);
    }

    public void restartGame() {
        stopTimer();
        if (difficulty != null) {
            initGame(difficulty);
        }
    }

    private void startTimer() {
        timerRunning = true;
        timerThread = new Thread(() -> {
            while (timerRunning) {
                try {
                    Thread.sleep(1000);
                    if (timerRunning) {
                        int elapsedSeconds = (int) ((System.currentTimeMillis() - startTime) / 1000);
                        timerLiveData.postValue(elapsedSeconds);
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        timerThread.start();
    }

    public void stopTimer() {
        timerRunning = false;
        if (timerThread != null) {
            timerThread.interrupt();
            timerThread = null;
        }
    }


    private void saveGameResult(boolean isWin) {
        if (isWin) {
            preferences.incrementWins();
        }
    }

    private void checkAndUpdateHighScore() {
        if (difficulty != null && finalTime > 0) {
            long currentBest = preferences.getHighScore(difficulty.name());
            if (finalTime < currentBest) {
                preferences.setHighScore(difficulty.name(), finalTime);
                bestTimeLiveData.setValue(finalTime);
            }
        }
    }

    private void checkAchievements() {
        if (difficulty == Difficulty.EXPERT && finalTime < 100) {
            preferences.unlockAchievement("expert_under_100");
        }

        if (difficulty == Difficulty.BEGINNER && finalTime < 10) {
            preferences.unlockAchievement("beginner_under_10");
        }

        int totalWins = preferences.getTotalWins();
        if (totalWins >= 10) {
            preferences.unlockAchievement("first_10_wins");
        }
        if (totalWins >= 50) {
            preferences.unlockAchievement("master_50_wins");
        }
    }

    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    // ============== Getter 方法 ==============

    public LiveData<Board> getBoardLiveData() { return boardLiveData; }
    public LiveData<Integer> getTimerLiveData() { return timerLiveData; }
    public LiveData<Boolean> getGameOverLiveData() { return gameOverLiveData; }
    public LiveData<Boolean> getGameWonLiveData() { return gameWonLiveData; }
    public LiveData<Long> getBestTimeLiveData() { return bestTimeLiveData; }
    public LiveData<String> getGameStatusLiveData() { return gameStatusLiveData; }

    public Board getBoard() { return board; }
    public Difficulty getDifficulty() { return difficulty; }
    public long getCurrentTime() { return (System.currentTimeMillis() - startTime) / 1000; }
    public long getFinalTime() { return finalTime; }
    public long getBestTime() {
        Long bestTime = bestTimeLiveData.getValue();
        return bestTime != null ? bestTime : Long.MAX_VALUE;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopTimer();
    }
}