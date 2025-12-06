package com.example.mindsweeper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import com.example.mindsweeper.R;
import com.example.mindsweeper.viewmodel.SettingsViewModel;

public class SettingsActivity extends AppCompatActivity {
    private SettingsViewModel viewModel;

    private SwitchCompat switchSound;
    private SwitchCompat switchVibration;
    private SwitchCompat switchAnimations;
    private RadioGroup radioDifficulty;
    private Button btnSaveSettings;
    private Button btnBackToMenu;
    private Button btnResetHighScores;
    private Button btnClearStats;
    private Button btnExportData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // 初始化 ViewModel
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        // 初始化视图
        initializeViews();

        // 设置数据观察
        setupObservers();

        // 设置按钮点击事件
        setupButtonListeners();
    }

    private void initializeViews() {
        switchSound = findViewById(R.id.switchSound);
        switchVibration = findViewById(R.id.switchVibration);
        switchAnimations = findViewById(R.id.switchAnimations);
        radioDifficulty = findViewById(R.id.radioDifficulty);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);
        btnBackToMenu = findViewById(R.id.btnBackToMenu);
        btnResetHighScores = findViewById(R.id.btnResetHighScores);
        btnClearStats = findViewById(R.id.btnClearStats);
        btnExportData = findViewById(R.id.btnExportData);
    }

    private void setupObservers() {
        // 观察音效设置
        viewModel.getSoundEnabled().observe(this, enabled -> {
            if (switchSound != null) {
                switchSound.setChecked(enabled);
            }
        });

        // 观察震动设置
        viewModel.getVibrationEnabled().observe(this, enabled -> {
            if (switchVibration != null) {
                switchVibration.setChecked(enabled);
            }
        });

        // 观察动画设置
        viewModel.getAnimationsEnabled().observe(this, enabled -> {
            if (switchAnimations != null) {
                switchAnimations.setChecked(enabled);
            }
        });

        // 观察默认难度设置
        viewModel.getLastDifficulty().observe(this, difficulty -> {
            selectDifficultyRadioButton(difficulty);
        });
    }

    private void setupButtonListeners() {
        // 保存设置
        btnSaveSettings.setOnClickListener(v -> {
            saveSettings();
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        });

        // 返回主菜单
        btnBackToMenu.setOnClickListener(v -> finish());

        // 重置最高分
        btnResetHighScores.setOnClickListener(v -> {
            showResetHighScoresDialog();
        });

        // 清除所有统计
        btnClearStats.setOnClickListener(v -> {
            showClearStatsDialog();
        });

        // 导出数据
        btnExportData.setOnClickListener(v -> {
            showExportDataToast();
        });
    }

    private void selectDifficultyRadioButton(String difficulty) {
        if (difficulty == null) {
            difficulty = "BEGINNER"; // 默认值
        }

        switch (difficulty) {
            case "BEGINNER":
                RadioButton radioBeginner = findViewById(R.id.radioBeginner);
                if (radioBeginner != null) {
                    radioBeginner.setChecked(true);
                }
                break;
            case "INTERMEDIATE":
                RadioButton radioIntermediate = findViewById(R.id.radioIntermediate);
                if (radioIntermediate != null) {
                    radioIntermediate.setChecked(true);
                }
                break;
            case "EXPERT":
                RadioButton radioExpert = findViewById(R.id.radioExpert);
                if (radioExpert != null) {
                    radioExpert.setChecked(true);
                }
                break;
            default:
                // 默认选择初级
                RadioButton defaultRadio = findViewById(R.id.radioBeginner);
                if (defaultRadio != null) {
                    defaultRadio.setChecked(true);
                }
        }
    }

    private void saveSettings() {
        // 保存音效设置
        viewModel.setSoundEnabled(switchSound.isChecked());

        // 保存震动设置
        viewModel.setVibrationEnabled(switchVibration.isChecked());

        // 保存动画设置
        viewModel.setAnimationsEnabled(switchAnimations.isChecked());

        // 保存默认难度
        saveSelectedDifficulty();
    }

    private void saveSelectedDifficulty() {
        int selectedId = radioDifficulty.getCheckedRadioButtonId();
        String difficulty = "BEGINNER"; // 默认值

        if (selectedId == R.id.radioBeginner) {
            difficulty = "BEGINNER";
        } else if (selectedId == R.id.radioIntermediate) {
            difficulty = "INTERMEDIATE";
        } else if (selectedId == R.id.radioExpert) {
            difficulty = "EXPERT";
        }

        viewModel.setLastDifficulty(difficulty);
    }

    private void showResetHighScoresDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset High Scores")
                .setMessage("Are you sure you want to reset all high scores?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    viewModel.resetHighScores();
                    Toast.makeText(SettingsActivity.this,
                            "High scores have been reset", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showClearStatsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Statistics")
                .setMessage("This will reset ALL game statistics including:\n\n" +
                        "• High scores\n• Game counts\n• Win rates\n• Achievements\n\n" +
                        "This action cannot be undone!")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    viewModel.clearAllData();
                    Toast.makeText(SettingsActivity.this,
                            "All statistics have been cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showExportDataToast() {
        Toast.makeText(this,
                "Export feature will be available in the next update",
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 当从其他页面返回时，确保显示当前设置
        String difficulty = viewModel.getLastDifficultySync();
        selectDifficultyRadioButton(difficulty);
    }
}