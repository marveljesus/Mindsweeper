package com.example.mindsweeper.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.mindsweeper.data.AppPreferences;

public class SettingsViewModel extends AndroidViewModel {
    private AppPreferences preferences;

    private MutableLiveData<Boolean> soundEnabled = new MutableLiveData<>();
    private MutableLiveData<Boolean> vibrationEnabled = new MutableLiveData<>();
    private MutableLiveData<Boolean> animationsEnabled = new MutableLiveData<>(true);
    private MutableLiveData<String> lastDifficulty = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        preferences = AppPreferences.getInstance(application);

        // 初始化设置值
        soundEnabled.setValue(preferences.isSoundEnabled());
        vibrationEnabled.setValue(preferences.isVibrationEnabled());
        lastDifficulty.setValue(preferences.getLastDifficulty());
    }

    // ============== Getter 方法 ==============
    public LiveData<Boolean> getSoundEnabled() {
        return soundEnabled;
    }

    public LiveData<Boolean> getVibrationEnabled() {
        return vibrationEnabled;
    }

    public LiveData<Boolean> getAnimationsEnabled() {
        return animationsEnabled;
    }

    // 添加这个方法！
    public LiveData<String> getLastDifficulty() {
        return lastDifficulty;
    }

    // 也可以添加一个同步版本的方法
    public String getLastDifficultySync() {
        return preferences.getLastDifficulty();
    }

    // ============== Setter 方法 ==============
    public void setSoundEnabled(boolean enabled) {
        preferences.setSoundEnabled(enabled);
        soundEnabled.setValue(enabled);
    }

    public void setVibrationEnabled(boolean enabled) {
        preferences.setVibrationEnabled(enabled);
        vibrationEnabled.setValue(enabled);
    }

    public void setAnimationsEnabled(boolean enabled) {
        animationsEnabled.setValue(enabled);
        // 如果需要持久化，可以保存到 preferences
        // preferences.setAnimationsEnabled(enabled);
    }

    public void setLastDifficulty(String difficulty) {
        preferences.setLastDifficulty(difficulty);
        lastDifficulty.setValue(difficulty);
    }

    // ============== 数据管理方法 ==============
    public void resetHighScores() {
        preferences.resetHighScores();
    }

    public void clearAllData() {
        preferences.clearAllData();
        // 重置 UI 状态
        soundEnabled.setValue(true);
        vibrationEnabled.setValue(true);
        animationsEnabled.setValue(true);
        lastDifficulty.setValue("BEGINNER");
    }
}