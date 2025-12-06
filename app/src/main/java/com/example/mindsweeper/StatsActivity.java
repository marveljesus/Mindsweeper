package com.example.mindsweeper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.mindsweeper.R;
import com.example.mindsweeper.data.AppPreferences;
import com.example.mindsweeper.viewmodel.StatsViewModel;

public class StatsActivity extends AppCompatActivity {
    private StatsViewModel viewModel;
    private AppPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);
        preferences = AppPreferences.getInstance(this);

        // 初始化视图
        initViews();
        setupButtonListeners();
    }

    private void initViews() {
        // 获取所有TextView
        TextView tvBeginnerBest = findViewById(R.id.tvBeginnerBest);
        TextView tvIntermediateBest = findViewById(R.id.tvIntermediateBest);
        TextView tvExpertBest = findViewById(R.id.tvExpertBest);
        TextView tvTimeTrialBest = findViewById(R.id.tvTimeTrialBest);
        TextView tvTotalGames = findViewById(R.id.tvTotalGames);
        TextView tvTotalWins = findViewById(R.id.tvTotalWins);
        TextView tvWinRate = findViewById(R.id.tvWinRate);
        TextView tvAchievements = findViewById(R.id.tvAchievements);
        ProgressBar progressWinRate = findViewById(R.id.progressWinRate);

        // 设置最佳时间
        tvBeginnerBest.setText(preferences.getHighScoreFormatted("BEGINNER"));
        tvIntermediateBest.setText(preferences.getHighScoreFormatted("INTERMEDIATE"));
        tvExpertBest.setText(preferences.getHighScoreFormatted("EXPERT"));
        tvTimeTrialBest.setText(preferences.getHighScoreFormatted("TIME_TRIAL")); // 需要确保这个模式存在

        // 设置总体统计
        int totalGames = preferences.getTotalGamesPlayed();
        int totalWins = preferences.getTotalWins();
        float winRate = preferences.getWinRate();

        tvTotalGames.setText(String.valueOf(totalGames));
        tvTotalWins.setText(String.valueOf(totalWins));
        tvWinRate.setText(String.format("%.1f%%", winRate));

        // 设置进度条
        progressWinRate.setProgress((int) winRate);

        // 设置成就（这里需要根据您的成就系统来实现）
        String achievementsText = getAchievementsText();
        tvAchievements.setText(achievementsText);
    }

    private void setupButtonListeners() {
        // 返回按钮
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭当前Activity，返回上一个Activity
            }
        });

        // 重置统计按钮
        Button btnResetStats = findViewById(R.id.btnResetStats);
        btnResetStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetConfirmationDialog();
            }
        });
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Statistics")
                .setMessage("Are you sure you want to reset all statistics? This action cannot be undone.")
                .setPositiveButton("Reset", (dialog, which) -> {
                    resetStatistics();
                    Toast.makeText(StatsActivity.this, "Statistics reset successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetStatistics() {
        // 重置所有统计数据
        preferences.resetAllStatistics();

        // 重新加载数据
        initViews();
    }

    private String getAchievementsText() {
        // 这里实现您的成就逻辑
        // 例如：
        StringBuilder achievements = new StringBuilder();

        if (preferences.getTotalWins() >= 1) {
            achievements.append("✓ First Win\n");
        }
        if (preferences.getTotalWins() >= 10) {
            achievements.append("✓ 10 Wins\n");
        }
        if (preferences.getTotalWins() >= 100) {
            achievements.append("✓ 100 Wins\n");
        }

        // 检查每个难度的最佳时间
        if (!preferences.getHighScoreFormatted("BEGINNER").equals("--:--")) {
            achievements.append("✓ Beginner Master\n");
        }
        if (!preferences.getHighScoreFormatted("EXPERT").equals("--:--")) {
            achievements.append("✓ Expert Master\n");
        }

        return achievements.length() > 0 ? achievements.toString() : "No achievements yet";
    }

}