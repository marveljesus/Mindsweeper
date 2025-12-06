package com.example.mindsweeper;


import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.example.mindsweeper.R;
import com.example.mindsweeper.data.AppPreferences;
import com.example.mindsweeper.model.Difficulty;

public class MainActivity extends AppCompatActivity {
    private AppPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = AppPreferences.getInstance(this);

        // 检查是否是第一次使用
        if (preferences.isFirstTimeUser()) {
            showWelcomeDialog();
            preferences.setFirstTimeUserComplete();
        }

        // 显示玩家统计数据
        TextView tvStats = findViewById(R.id.tvStats);
        int totalGames = preferences.getTotalGamesPlayed();
        int totalWins = preferences.getTotalWins();
        float winRate = preferences.getWinRate();
        tvStats.setText(String.format("Games: %d | Wins: %d | Win Rate: %.1f%%",
                totalGames, totalWins, winRate));

        // 设置按钮点击事件
        Button btnBeginner = findViewById(R.id.btnBeginner);
        Button btnIntermediate = findViewById(R.id.btnIntermediate);
        Button btnExpert = findViewById(R.id.btnExpert);
        Button btnCustom = findViewById(R.id.btnCustom);
        Button btnStats = findViewById(R.id.btnStats);
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnTimeTrial = findViewById(R.id.btnTimeTrial);

        btnBeginner.setOnClickListener(v -> startGame(Difficulty.BEGINNER));
        btnIntermediate.setOnClickListener(v -> startGame(Difficulty.INTERMEDIATE));
        btnExpert.setOnClickListener(v -> startGame(Difficulty.EXPERT));
        btnCustom.setOnClickListener(v -> showCustomGameDialog());
        btnStats.setOnClickListener(v -> startStatsActivity());
        btnSettings.setOnClickListener(v -> startSettingsActivity());
        btnTimeTrial.setOnClickListener(v -> startTimeTrialMode());
    }

    private void startGame(Difficulty difficulty) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("DIFFICULTY", difficulty);
        startActivity(intent);
    }

    private void startStatsActivity() {
        Intent intent = new Intent(this, StatsActivity.class);
        startActivity(intent);
    }

    private void startSettingsActivity() {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivity(intent);
    }

    private void startTimeTrialMode() {
        // 这里可以添加计时模式的特殊逻辑
        startGame(Difficulty.BEGINNER); // 暂时使用初级难度
    }

    private void showCustomGameDialog() {
        // 自定义游戏对话框
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Custom Game")
                .setMessage("Custom game feature will be available in the next update")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showWelcomeDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Welcome to MindSweeper!")
                .setMessage(getString(R.string.msg_welcome))
                .setPositiveButton("Let's Play!", null)
                .show();
    }
}